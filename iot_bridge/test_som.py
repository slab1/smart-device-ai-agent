import unittest
from unittest.mock import MagicMock

class TestVisualGroundingLogic(unittest.TestCase):
    def test_som_indexing(self):
        # Simulate elements extracted from screen
        elements = [
            {"id": 1, "text": "Search", "bounds": [10, 10, 100, 50]},
            {"id": 2, "text": "Settings", "bounds": [10, 60, 100, 100]}
        ]
        
        # Verify SoM mapping format expected by VLM
        formatted_prompt_elements = []
        for idx, el in enumerate(elements):
            formatted_prompt_elements.append(f"[{idx + 1}] {el['text']} at bounds {el['bounds']}")
            
        self.assertEqual(formatted_prompt_elements[0], "[1] Search at bounds [10, 10, 100, 50]")
        self.assertEqual(formatted_prompt_elements[1], "[2] Settings at bounds [10, 60, 100, 100]")
        print("SoM Visual Grounding logic test passed successfully!")

if __name__ == "__main__":
    unittest.main()
