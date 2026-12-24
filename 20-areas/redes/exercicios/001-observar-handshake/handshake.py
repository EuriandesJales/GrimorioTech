import socket

with socket.create_connection(("example.com", 443), timeout=5) as s:
    print(s.getsockname(), "->", s.getpeername())
