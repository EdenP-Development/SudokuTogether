import unittest
from runtime_footprint import parse_launch, parse_memory

class RuntimeFootprintTest(unittest.TestCase):
    def test_launch(self):
        self.assertEqual(parse_launch("Status: ok\nTotalTime: 812\nWaitTime: 831\n")["TotalTime"], 812)
        for raw in ("Status: timeout\nTotalTime: 12", "Status: ok\n", "Status: ok\nTotalTime: 0"):
            with self.assertRaises(ValueError):
                parse_launch(raw)

    def test_memory(self):
        self.assertEqual(parse_memory("TOTAL PSS: 123456 TOTAL RSS: 234567 TOTAL SWAP PSS: 10"),
                         {"PSS": 123456, "RSS": 234567, "SWAP PSS": 10})
        with self.assertRaises(ValueError):
            parse_memory("No process found")

if __name__ == "__main__":
    unittest.main()
