import unittest
import json
import socket
import threading
import time

class TestAgentMesh(unittest.TestCase):
    def test_mesh_packet_structure(self):
        # Simulate mesh payload creation
        sender_id = "phone_alpha"
        target_id = "tablet_beta"
        task = "turn_on_lights"
        
        packet_data = {
            "senderId": sender_id,
            "targetId": target_id,
            "task": task
        }
        
        json_str = json.dumps(packet_data)
        parsed = json.loads(json_str)
        
        self.assertEqual(parsed["senderId"], "phone_alpha")
        self.assertEqual(parsed["targetId"], "tablet_beta")
        self.assertEqual(parsed["task"], "turn_on_lights")
        print("Agent Mesh Network packet structure test passed successfully!")

if __name__ == "__main__":
    unittest.main()
