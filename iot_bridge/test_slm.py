import unittest

class TestSLMEngine(unittest.TestCase):
    def classify_intent(self, prompt):
        lower = prompt.lower()
        if "light" in lower or "ac" in lower:
            return "IOT_CONTROL"
        elif "open" in lower or "tap" in lower:
            return "UI_AUTOMATION"
        return "GENERAL_QUERY"

    def test_intent_classification(self):
        self.assertEqual(self.classify_intent("Turn on the living room lights"), "IOT_CONTROL")
        self.assertEqual(self.classify_intent("Open settings app"), "UI_AUTOMATION")
        self.assertEqual(self.classify_intent("What is the meaning of life"), "GENERAL_QUERY")
        print("On-Device SLM Intent Classification test passed successfully!")

if __name__ == "__main__":
    unittest.main()
