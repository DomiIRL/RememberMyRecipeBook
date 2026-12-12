import json, unittest

from publish_jobs import missing, outputs

CF = "RememberMyRecipeBook-1.0.0-26.3-fabric.jar"


class MissingTest(unittest.TestCase):
    def test_skips_what_each_site_has(self):
        pairs = missing(["26.3-fabric", "26.4-fabric"], "1.0.0", {CF}, {"1.0.0+26.4-fabric"})
        self.assertEqual(pairs, [("26.3-fabric", "Modrinth"), ("26.4-fabric", "Curseforge")])

    def test_other_versions_do_not_count(self):
        pairs = missing(["26.3-fabric"], "1.0.1", {CF}, {"1.0.0+26.3-fabric"})
        self.assertEqual(pairs, [("26.3-fabric", "Modrinth"), ("26.3-fabric", "Curseforge")])

    def test_nothing_missing(self):
        self.assertEqual(missing(["1.0.11.0.0-forge"], "1.0.0", {"RememberMyRecipeBook-1.0.0-1.0.11.0.0-forge.jar"}, {"1.0.0+1.0.11.0.0-forge"}), [])

    def test_outputs_build_each_node_once(self):
        nodes, jobs = outputs([("26.4-fabric", "Curseforge"), ("26.4-fabric", "Modrinth")])
        self.assertEqual(json.loads(nodes.removeprefix("nodes=")), ["26.4-fabric"])
        self.assertEqual(len(json.loads(jobs.removeprefix("jobs="))), 2)


if __name__ == "__main__":
    unittest.main()
