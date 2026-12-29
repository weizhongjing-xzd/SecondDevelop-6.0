import re
p = r"c:\Users\35652\.cursor\projects\d-SecondDevelop-6-0-SecondDevelop-6-0\attachments\a2907b47-7d99-4310-a2e6-5ac2b6778d3e\_______.txt"
raw = open(p, encoding="utf-8", errors="replace").read()
m = re.search(r'"data":\s*\[(.*)\]\s*\}\s*$', raw, re.S)
body = m.group(1)
parts = re.split(r"\},\s*\{", body)
parts[0] = parts[0].lstrip("{")
parts[-1] = parts[-1].rstrip("}")
print("person objects:", len(parts))
keys = set()
for part in parts:
    blob = "{" + part + "}"
    for km in re.finditer(r'"([a-zA-Z][a-zA-Z0-9_]*)"\s*:', blob):
        keys.add(km.group(1))
print("unique field names:", len(keys))
for k in sorted(keys):
    print(k)