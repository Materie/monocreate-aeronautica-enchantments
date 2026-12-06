"""Offline source/resource boundary checks. Local AI-assisted authorship; scoped LICENSE."""
import json, pathlib, subprocess, sys, unittest, hashlib
ROOT = pathlib.Path(__file__).resolve().parent
class PortableTests(unittest.TestCase):
    def test_explicit_source_boundary(self):
        spec = json.loads((ROOT/'SOURCE-MANIFEST.json').read_bytes())
        self.assertEqual(len(spec['source_files']), len(set(spec['source_files'])))
        for n in spec['source_files']:
            self.assertTrue((ROOT/n).is_file(), n)
            self.assertNotIn('..', pathlib.PurePosixPath(n).parts)
        self.assertTrue(all(n.startswith('src/main/java/local/monocreate/') for n in spec['java_files']))
    def test_resource_integrity(self):
        spec = json.loads((ROOT/'SOURCE-MANIFEST.json').read_bytes())
        self.assertEqual(len(spec['resources']), len({r['archive'] for r in spec['resources']}))
        for r in spec['resources']:
            raw = (ROOT/r['source']).read_bytes()
            self.assertEqual(hashlib.sha256(raw).hexdigest(), r['sha256'])
            if r['archive'].endswith('.json'): json.loads(raw)
        self.assertFalse(any(r['archive'].endswith(('.jar','.nbt')) for r in spec['resources']))
    def test_installer_rejected(self):
        result = subprocess.run([sys.executable, '-B', str(ROOT/'build.py'), '--libraries', '.', '--mods', '.', '--install'], capture_output=True, text=True)
        self.assertNotEqual(result.returncode, 0)
        self.assertIn('unrecognized arguments', result.stderr)
if __name__ == '__main__': unittest.main()
