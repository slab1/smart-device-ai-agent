import requests
import json
import logging

class HomeAssistantClient:
    """
    Python client for interacting with Home Assistant REST API.
    Designed to be used by an orchestrator to bridge Phone UI automation with Smart Home IoT.
    """
    def __init__(self, base_url: str, token: str):
        self.base_url = base_url.rstrip("/")
        self.headers = {
            "Authorization": f"Bearer {token}",
            "Content-Type": "application/json"
        }
        self.logger = logging.getLogger(__name__)

    def _post(self, endpoint: str, payload: dict = None):
        try:
            response = requests.post(f"{self.base_url}/api/services/{endpoint}", headers=self.headers, json=payload)
            response.raise_for_status()
            return response.json()
        except Exception as e:
            self.logger.error(f"HA service call failed: {e}")
            return None

    def list_entities(self):
        """Fetches all entity states from HA."""
        response = requests.get(f"{self.base_url}/api/states", headers=self.headers)
        response.raise_for_status()
        return response.json()

    def turn_on(self, entity_id: str, **kwargs):
        """Standard turn_on service for lights, switches, inputs, etc."""
        domain = entity_id.split('.')[0]
        payload = {"entity_id": entity_id, **kwargs}
        return self._post(f"{domain}/turn_on", payload)

    def turn_off(self, entity_id: str):
        domain = entity_id.split('.')[0]
        payload = {"entity_id": entity_id}
        return self._post(f"{domain}/turn_off", payload)

    def set_temperature(self, entity_id: str, temperature: float):
        payload = {"entity_id": entity_id, "temperature": temperature}
        return self._post("climate/set_temperature", payload)

if __name__ == "__main__":
    # Example usage / test interface
    # client = HomeAssistantClient("http://192.168.1.100:8123", "your_long_lived_access_token")
    # print(client.list_entities())
    pass
