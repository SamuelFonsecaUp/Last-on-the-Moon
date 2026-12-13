"""Gera um template de estrutura vazio (só ar) para GameTests.

Uso: python docs/conhecimento/scripts/make_empty_structure.py SAIDA.nbt X Y Z
Ex.:  python docs/conhecimento/scripts/make_empty_structure.py src/gametest/resources/data/lastonthemoon/structure/empty_16x8x16.nbt 16 8 16
"""
import gzip, struct, sys

def s(v):
    b = v.encode("utf-8")
    return struct.pack(">H", len(b)) + b

def named(tag_id, name, payload):
    return bytes([tag_id]) + s(name) + payload

out, x, y, z = sys.argv[1], int(sys.argv[2]), int(sys.argv[3]), int(sys.argv[4])
body = b""
body += named(3, "DataVersion", struct.pack(">i", 3955))                      # 1.21.1
body += named(9, "size", bytes([3]) + struct.pack(">i", 3) + struct.pack(">iii", x, y, z))
palette_entry = named(8, "Name", s("minecraft:air")) + b"\x00"
body += named(9, "palette", bytes([10]) + struct.pack(">i", 1) + palette_entry)
body += named(9, "blocks", bytes([0]) + struct.pack(">i", 0))
body += named(9, "entities", bytes([0]) + struct.pack(">i", 0))
root = named(10, "", body + b"\x00")
with open(out, "wb") as f:
    f.write(gzip.compress(root, mtime=0))
