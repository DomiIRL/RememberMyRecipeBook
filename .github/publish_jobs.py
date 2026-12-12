# Prints the build and upload jobs of a publish run as GitHub step outputs: every node:platform pair whose jar is not
# on that site yet, so publishing the same mod.version again only uploads the nodes added since.
# Usage: publish_jobs.py <mod.version> [node:platform ...]   (pairs given: exactly those, nothing skipped)
import json, os, subprocess, sys, tomllib, urllib.error, urllib.request

# Empty until the projects exist; then a publish run stops here instead of uploading anywhere
_MOD = tomllib.load(open(os.path.join(os.path.dirname(__file__), "..", "stonecutter.properties.toml"), "rb"))["mod"]
CURSEFORGE_PROJECT = _MOD["curseforge_id"]
MODRINTH_PROJECT = _MOD["modrinth_id"]
PLATFORMS = ("Modrinth", "Curseforge")


def get(url, headers={}):
    req = urllib.request.Request(url, headers={"User-Agent": "RememberMyRecipeBook-publish", **headers})
    with urllib.request.urlopen(req, timeout=30) as r:
        return json.load(r)


def curseforge_files():
    # The core API needs a key the project does not have; this is the list the CurseForge site itself pages through
    names, page = set(), 0
    while True:
        d = get(f"https://www.curseforge.com/api/v1/mods/{CURSEFORGE_PROJECT}/files?pageIndex={page}&pageSize=50")
        names |= {f["fileName"] for f in d["data"]}
        page += 1
        if page * 50 >= d["pagination"].get("totalCount", 0):
            return names


def modrinth_versions():
    # A draft or a project under review answers 404 to a token without PROJECT_READ, which the upload token lacks;
    # treated as no versions, so the first release of a new project uploads everything
    headers = {"Authorization": os.environ["MODRINTH_TOKEN"]}
    try:
        return {v["version_number"] for v in get(f"https://api.modrinth.com/v2/project/{MODRINTH_PROJECT}/version", headers)}
    except urllib.error.HTTPError as e:
        if e.code != 404:
            raise
        return set()


def missing(nodes, version, on_curseforge, on_modrinth):
    pairs = []
    for node in nodes:
        if f"{version}+{node}" not in on_modrinth:
            pairs.append((node, "Modrinth"))
        # CurseForge stores the jar name with "+" turned into "-"
        if f"RememberMyRecipeBook-{version}-{node}.jar" not in on_curseforge:
            pairs.append((node, "Curseforge"))
    return pairs


def outputs(pairs):
    return ["nodes=" + json.dumps(sorted({n for n, _ in pairs})),
            "jobs=" + json.dumps([{"node": n, "platform": p} for n, p in pairs])]


if __name__ == "__main__":
    if not CURSEFORGE_PROJECT or not MODRINTH_PROJECT:
        raise SystemExit("mod.curseforge_id and mod.modrinth_id in stonecutter.properties.toml are not set")
    version, only = sys.argv[1], sys.argv[2:]
    if only:
        pairs = [tuple(p.split(":")) for p in only]
    else:
        nodes = json.loads(subprocess.check_output([sys.executable, ".github/nodes.py"]))
        pairs = missing(nodes, version, curseforge_files(), modrinth_versions())
        done = len(nodes) * len(PLATFORMS) - len(pairs)
        print(f"{done} uploads of {version} already on the sites, {len(pairs)} to go: {pairs}", file=sys.stderr)
    for line in outputs(pairs):
        print(line)
