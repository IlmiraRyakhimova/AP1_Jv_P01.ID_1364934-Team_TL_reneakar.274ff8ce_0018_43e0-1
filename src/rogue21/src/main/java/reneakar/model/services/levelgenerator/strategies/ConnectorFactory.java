package reneakar.model.services.levelgenerator.strategies;

import reneakar.model.services.levelgenerator.algorithms.connectors.RoomConnector;
import reneakar.model.services.levelgenerator.algorithms.connectors.SimpleConnector;

public class ConnectorFactory {
  public static RoomConnector createConnector(String algorithm) {
    switch (algorithm.toUpperCase()) {
      case "SIMPLE":
        return new SimpleConnector();
      default:
        return new SimpleConnector();
    }
  }
}
