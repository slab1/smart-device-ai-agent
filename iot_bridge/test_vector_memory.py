import unittest
import math

class TestVectorMemoryLogic(unittest.TestCase):
    def text_to_vector(self, text):
        vector_size = 32
        vector = [0.0] * vector_size
        words = text.lower().split()
        for word in words:
            h = abs(hash(word)) % vector_size
            vector[h] += 1.0
        mag = math.sqrt(sum(v * v for v in vector))
        if mag > 0:
            vector = [v / mag for v in vector]
        return vector

    def cosine_similarity(self, v1, v2):
        dot = sum(a * b for a, b in zip(v1, v2))
        m1 = math.sqrt(sum(a * a for a in v1))
        m2 = math.sqrt(sum(b * b for b in v2))
        if m1 == 0 or m2 == 0:
            return 0.0
        return dot / (m1 * m2)

    def test_semantic_recall(self):
        v1 = self.text_to_vector("turn on living room lights")
        v2 = self.text_to_vector("turn on living room lights")
        v3 = self.text_to_vector("open calculator app")

        sim_identical = self.cosine_similarity(v1, v2)
        sim_different = self.cosine_similarity(v1, v3)

        self.assertAlmostEqual(sim_identical, 1.0)
        self.assertTrue(sim_identical > sim_different)
        print("Vector Memory semantic similarity test passed successfully!")

if __name__ == "__main__":
    unittest.main()
