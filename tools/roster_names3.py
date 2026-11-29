"""Third roster batch: 4 more names per body plan (152). Same rules as roster_names2 (unique, no fang/paw/horn/wing/claw endings), appended AFTER
the first two rosters so nothing already generated changes."""
import random, re, os
import roster_names as N1, roster_names2 as N2

PER_PLAN = 4

def build():
    taken = {n.lower() for v in N1.NAMES.values() for n in v}
    taken |= {n.lower() for v in N2.build().values() for n in v}
    src = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src/main/java/dev/mythlings/core/Species.java")
    txt = open(src).read()
    txt = re.sub(r"// <generated:species-methods>.*?// </generated:species-methods>", "", txt, flags=re.S)
    taken |= set(re.findall(r'add\("(\w+)", "', txt))
    out = {}
    for pid in N1.NAMES:
        stems, ends = N2.PARTS[pid]
        combos = [s + e for s in stems for e in ends]
        random.Random("n3/" + pid).shuffle(combos)
        got = []
        for c in combos:
            n = c[0].upper() + c[1:].lower()
            if n.lower() in taken or N2.BAD.search(n.lower()) or len(n) < 4 or len(n) > 14: continue
            taken.add(n.lower()); got.append(n)
            if len(got) == PER_PLAN: break
        assert len(got) == PER_PLAN, (pid, len(got))
        out[pid] = got
    return out

if __name__ == "__main__":
    o = build(); a = [n for v in o.values() for n in v]
    print(len(a), len({x.lower() for x in a}))
