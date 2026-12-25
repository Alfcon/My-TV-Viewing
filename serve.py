#!/usr/bin/env python3
"""Local static server for My TV Viewing.

The server is started first, then the default browser is opened with a
cache-busting query once the socket is listening. If the requested port is
already serving another app (for example an older "My Viewing" server), the
launcher picks the next free port instead of opening the wrong page.
"""

import argparse
import http.server
import os
import socket
import threading
import time
import urllib.request
import webbrowser

APP_TITLE = b"<title>My TV Viewing</title>"


class Handler(http.server.SimpleHTTPRequestHandler):
    def end_headers(self):
        if self.path in ("", "/") or self.path.endswith(".html"):
            self.send_header("Cache-Control", "no-store")
        super().end_headers()


class Server(http.server.ThreadingHTTPServer):
    daemon_threads = True
    # HTTPServer sets this to True, which on Windows allows two processes to bind
    # the same port. Keep it exclusive so a stale old server cannot win the port.
    allow_reuse_address = False


def port_in_use(port):
    try:
        with socket.create_connection(("127.0.0.1", port), timeout=0.2):
            return True
    except OSError:
        return False


def is_this_app(port):
    """Return True when something on this port is already My TV Viewing."""
    try:
        with urllib.request.urlopen(f"http://127.0.0.1:{port}/index.html", timeout=1.0) as response:
            return APP_TITLE in response.read(8192)
    except Exception:
        return False


def open_page(port):
    url = f"http://127.0.0.1:{port}/index.html?server={int(time.time())}"
    print(f"Opening {url}")
    if not webbrowser.open(url):
        print(f"Could not open a browser automatically. Open {url}")


def open_when_ready(port):
    for _ in range(100):
        try:
            with socket.create_connection(("127.0.0.1", port), timeout=0.1):
                break
        except OSError:
            time.sleep(0.1)
    else:
        print(f"Server did not become ready. Open http://127.0.0.1:{port}/index.html")
        return
    open_page(port)


def main():
    parser = argparse.ArgumentParser(description="Serve My TV Viewing locally.")
    parser.add_argument("port", nargs="?", type=int, default=8000)
    parser.add_argument("--no-browser", action="store_true", help="Do not open the browser.")
    args = parser.parse_args()

    os.chdir(os.path.dirname(os.path.abspath(__file__)))

    server = None
    port = args.port
    for candidate in range(args.port, args.port + 20):
        if port_in_use(candidate):
            if is_this_app(candidate):
                print(f"My TV Viewing is already running on http://127.0.0.1:{candidate}/")
                if not args.no_browser:
                    open_page(candidate)
                return
            print(f"Port {candidate} is in use by another app; trying {candidate + 1}.")
            continue
        try:
            server = Server(("127.0.0.1", candidate), Handler)
            port = candidate
            break
        except OSError:
            print(f"Port {candidate} is in use by another app; trying {candidate + 1}.")

    if server is None:
        print(f"No free port found between {args.port} and {args.port + 19}.")
        return

    if not args.no_browser:
        threading.Thread(target=open_when_ready, args=(port,), daemon=True).start()

    print(f"Serving on http://127.0.0.1:{port}/  -  close this window to stop.")
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        pass
    finally:
        server.server_close()


if __name__ == "__main__":
    main()
