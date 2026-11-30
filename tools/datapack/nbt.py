"""Minimal NBT writer/reader (gzip) for vanilla structure templates. No third-party deps."""
import gzip, struct, io

class L(list):
    """NBT list with an explicit element tag id."""
    def __init__(self, tag, items=()): super().__init__(items); self.tag = tag
class Int(int): pass
class Byte(int): pass
class Long(int): pass
class Float(float): pass
class Double(float): pass

def _s(w, s): b = s.encode("utf-8"); w.write(struct.pack(">H", len(b))); w.write(b)
def _tag_of(v):
    if isinstance(v, bool): return 1
    if isinstance(v, Byte): return 1
    if isinstance(v, Long): return 4
    if isinstance(v, Float): return 5
    if isinstance(v, Double): return 6
    if isinstance(v, int): return 3
    if isinstance(v, str): return 8
    if isinstance(v, L): return 9
    if isinstance(v, dict): return 10
    raise TypeError(type(v))
def _payload(w, v):
    t = _tag_of(v)
    if t == 1: w.write(struct.pack(">b", int(v)))
    elif t == 3: w.write(struct.pack(">i", v))
    elif t == 4: w.write(struct.pack(">q", v))
    elif t == 5: w.write(struct.pack(">f", v))
    elif t == 6: w.write(struct.pack(">d", v))
    elif t == 8: _s(w, v)
    elif t == 9:
        w.write(struct.pack(">bi", v.tag, len(v)))
        for x in v: _payload(w, x)
    elif t == 10:
        for k, x in v.items():
            w.write(struct.pack(">b", _tag_of(x))); _s(w, k); _payload(w, x)
        w.write(b"\x00")
def dumps(root: dict) -> bytes:
    b = io.BytesIO(); b.write(b"\x0a"); _s(b, ""); _payload(b, root)
    return gzip.compress(b.getvalue(), mtime=0)   # mtime=0 => reproducible output

def loads(data: bytes) -> dict:
    r = io.BytesIO(gzip.decompress(data))
    def rs(): n, = struct.unpack(">H", r.read(2)); return r.read(n).decode("utf-8")
    def rp(t):
        if t == 1: return struct.unpack(">b", r.read(1))[0]
        if t == 2: return struct.unpack(">h", r.read(2))[0]
        if t == 3: return struct.unpack(">i", r.read(4))[0]
        if t == 4: return struct.unpack(">q", r.read(8))[0]
        if t == 5: return struct.unpack(">f", r.read(4))[0]
        if t == 6: return struct.unpack(">d", r.read(8))[0]
        if t == 8: return rs()
        if t == 9:
            et, n = struct.unpack(">bi", r.read(5)); return [rp(et) for _ in range(n)]
        if t == 10:
            d = {}
            while True:
                tt, = struct.unpack(">b", r.read(1))
                if tt == 0: return d
                k = rs(); d[k] = rp(tt)
        raise ValueError(t)
    assert r.read(1) == b"\x0a"; rs(); return rp(10)
