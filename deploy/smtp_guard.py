#!/usr/bin/env python3
"""Pasa a Mailpit solo el dialogo SMTP. Descarta sondeos HTTP del hosting."""

import socket
import threading

LISTEN = ("127.0.0.1", 1025)
MAILPIT_SOCKET = "/tmp/mailpit-smtp.sock"
SMTP_VERBS = (
    b"EHLO",
    b"HELO",
    b"MAIL",
    b"RCPT",
    b"DATA",
    b"RSET",
    b"NOOP",
    b"QUIT",
    b"AUTH",
    b"STARTTLS",
)


def relay(source, destination):
    try:
        while True:
            chunk = source.recv(65536)
            if not chunk:
                break
            destination.sendall(chunk)
    except OSError:
        pass
    finally:
        try:
            destination.shutdown(socket.SHUT_WR)
        except OSError:
            pass


def read_banner(upstream):
    banner = b""
    while b"\n" not in banner:
        chunk = upstream.recv(1024)
        if not chunk:
            return b""
        banner += chunk
        if len(banner) > 4096:
            return b""
    return banner


def handle(client):
    upstream = None
    try:
        client.settimeout(20)
        upstream = socket.socket(socket.AF_UNIX, socket.SOCK_STREAM)
        upstream.settimeout(20)
        upstream.connect(MAILPIT_SOCKET)
        banner = read_banner(upstream)
        if not banner:
            return
        client.sendall(banner)
        first = b""
        while b"\n" not in first:
            chunk = client.recv(1024)
            if not chunk:
                return
            first += chunk
            if len(first) > 4096:
                return
        verb = first.split(None, 1)[0].upper() if first.split() else b""
        if verb not in SMTP_VERBS:
            return
        upstream.sendall(first)
        client.settimeout(None)
        upstream.settimeout(None)
        thread = threading.Thread(target=relay, args=(client, upstream), daemon=True)
        thread.start()
        relay(upstream, client)
        thread.join()
    except OSError:
        pass
    finally:
        client.close()
        if upstream is not None:
            upstream.close()


def main():
    server = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
    server.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
    server.bind(LISTEN)
    server.listen(32)
    print("SMTP local listo.", flush=True)
    while True:
        client, _ = server.accept()
        threading.Thread(target=handle, args=(client,), daemon=True).start()


if __name__ == "__main__":
    main()
