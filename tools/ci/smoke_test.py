#!/usr/bin/env python3
"""Starts the real game with the mod and checks that it works.

server: boots a dedicated server, drives the /seasons commands over RCON,
        restarts it and verifies that the season was saved.
client: boots the game client (needs a display, for example xvfb-run) and
        verifies that mixins apply and resources load without errors.

Usage, from the project root: python3 tools/ci/smoke_test.py server|client
"""
import os
import re
import signal
import socket
import struct
import subprocess
import sys
import time
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
RUN = ROOT / "run"
PORT = 25575
PASSWORD = "smoke-test"
START_TIMEOUT = 20 * 60

FATAL = re.compile(r"Mixin apply (for mod realisticseasons )?failed|InvalidInjectionException|MixinTransformerError"
                   r"|---- Minecraft Crash Report ----|Failed to start the minecraft server"
                   r"|Encountered an unexpected exception|Exception in server tick loop")
# Errors, missing models, textures or data that concern this mod.
OWN_PROBLEM = re.compile(r"(ERROR|FATAL).*realisticseasons|realisticseasons.*(ERROR|FATAL)"
                         r"|(Missing textures?|Unable to load|Couldn't parse|Failed to load|missing sound).*realisticseasons"
                         r"|realisticseasons.*(Missing textures?|Unable to load|Couldn't parse|missing sound)",
                         re.IGNORECASE)


class Rcon:
    """Minimal client of the Source RCON protocol used by Minecraft."""

    def __init__(self, port, password):
        self.socket = socket.create_connection(("127.0.0.1", port), timeout=30)
        self.next_id = 0
        request = self._send(3, password)
        reply, _ = self._receive()
        if reply != request:
            raise RuntimeError("RCON login refused")

    def _send(self, kind, text):
        self.next_id += 1
        body = struct.pack("<ii", self.next_id, kind) + text.encode("utf-8") + b"\0\0"
        self.socket.sendall(struct.pack("<i", len(body)) + body)
        return self.next_id

    def _exactly(self, count):
        data = b""
        while len(data) < count:
            chunk = self.socket.recv(count - len(data))
            if not chunk:
                raise ConnectionError("RCON connection closed")
            data += chunk
        return data

    def _receive(self):
        length = struct.unpack("<i", self._exactly(4))[0]
        body = self._exactly(length)
        request, _ = struct.unpack("<ii", body[:8])
        return request, body[8:-2].decode("utf-8", "replace")

    def command(self, text):
        self._send(2, text)
        _, reply = self._receive()
        print(f"> /{text}\n  {reply}", flush=True)
        return reply

    def close(self):
        self.socket.close()


class Game:
    def __init__(self, task, log_name):
        self.log = ROOT / "build" / log_name
        self.log.parent.mkdir(parents=True, exist_ok=True)
        self.output = self.log.open("w")
        self.process = subprocess.Popen(["./gradlew", task, "--no-daemon", "--console=plain"], cwd=ROOT,
                                        stdout=self.output, stderr=subprocess.STDOUT, start_new_session=True)

    def text(self):
        return self.log.read_text(errors="replace")

    def wait_for(self, pattern, timeout=START_TIMEOUT):
        deadline = time.time() + timeout
        while time.time() < deadline:
            text = self.text()
            match = FATAL.search(text)
            if match:
                self.fail(f"the game failed: {match.group(0)}")
            if re.search(pattern, text):
                return
            if self.process.poll() is not None:
                self.fail(f"the game exited with code {self.process.returncode} before '{pattern}'")
            time.sleep(2)
        self.fail(f"timed out waiting for '{pattern}'")

    def check_log(self):
        problems = [line for line in self.text().splitlines() if OWN_PROBLEM.search(line) or FATAL.search(line)]
        if problems:
            self.fail("problems in the log:\n" + "\n".join(problems[:40]))

    def kill(self):
        if self.process.poll() is None:
            os.killpg(self.process.pid, signal.SIGKILL)
            self.process.wait()

    def fail(self, message):
        self.kill()
        print("\n".join(self.text().splitlines()[-150:]))
        sys.exit(f"SMOKE TEST FAILED: {message}")


def expect(reply, *fragments):
    for fragment in fragments:
        if fragment not in reply:
            raise AssertionError(f"expected '{fragment}' in: {reply}")


def start_server(log_name):
    game = Game("runServer", log_name)
    game.wait_for(r"Done \([0-9.,]+s\)!")
    game.wait_for(r"RCON running on", timeout=60)
    return game


def stop_server(game, rcon):
    rcon.command("save-all flush")
    rcon.command("stop")
    rcon.close()
    try:
        game.process.wait(timeout=180)
    except subprocess.TimeoutExpired:
        game.fail("the server did not stop")
    game.check_log()


def server():
    RUN.mkdir(exist_ok=True)
    (RUN / "eula.txt").write_text("eula=true\n")
    (RUN / "server.properties").write_text("\n".join([
        "online-mode=false", "level-type=minecraft\\:flat", "level-name=smoke-world", "enable-rcon=true",
        f"rcon.port={PORT}", f"rcon.password={PASSWORD}", "pause-when-empty-seconds=-1", "view-distance=4",
        "simulation-distance=4", "spawn-protection=0", ""]))

    game = start_server("smoke-server-1.log")
    try:
        rcon = Rcon(PORT, PASSWORD)
        expect(rcon.command("seasons info"), "Spring", "Day 1/30")
        expect(rcon.command("seasons set winter"), "Winter")
        expect(rcon.command("seasons info"), "Winter", "Day 1/30", "Spring")
        expect(rcon.command("seasons weather"), "Blizzard", "Wind")
        for weather in ("blizzard", "freezing_rain", "wind", "fog", "clear", "snow"):
            expect(rcon.command(f"seasons weather {weather}"), "Weather set")
            time.sleep(3)
        expect(rcon.command("seasons info"), "Weather: Snow")
        for weather in ("rain", "hail", "thunderstorm", "heatwave"):
            expect(rcon.command(f"seasons weather {weather}"), "does not occur")
        expect(rcon.command("seasons skip 3"), "3")
        expect(rcon.command("seasons info"), "Day 4/30")
        for season in ("spring", "summer", "autumn"):
            rcon.command(f"seasons set {season}")
            time.sleep(8)
            expect(rcon.command("seasons info"), season.capitalize(), "Day 1/30")
            expect(rcon.command("seasons weather rain"), "Weather set")
            expect(rcon.command("seasons weather snow"), "does not occur")
        expect(rcon.command("seasons skip 3"), "3")
        expect(rcon.command("seasons reload"), "reloaded")
        expect(rcon.command("seasons length"), "autumn 30")
        expect(rcon.command("seasons length autumn 10"), "autumn 10")
        expect(rcon.command("seasons info"), "Autumn", "Day 4/10")
        stop_server(game, rcon)

        print("Restarting to check that the season was saved", flush=True)
        game = start_server("smoke-server-2.log")
        rcon = Rcon(PORT, PASSWORD)
        expect(rcon.command("seasons info"), "Autumn", "Day 4/10")
        stop_server(game, rcon)
    except (AssertionError, OSError, RuntimeError) as error:
        game.fail(str(error))
    print("SERVER SMOKE TEST PASSED")


def client():
    game = Game("runClient", "smoke-client.log")
    # The block atlas is stitched near the end of resource loading.
    game.wait_for(r"Created: \d+x\d+x\d+ minecraft:textures/atlas/blocks")
    time.sleep(30)
    game.check_log()
    if game.process.poll() is not None:
        game.fail(f"the client exited on its own with code {game.process.returncode}")
    game.kill()
    print("CLIENT SMOKE TEST PASSED")


if __name__ == "__main__":
    modes = {"server": server, "client": client}
    if len(sys.argv) != 2 or sys.argv[1] not in modes:
        sys.exit(__doc__)
    modes[sys.argv[1]]()
