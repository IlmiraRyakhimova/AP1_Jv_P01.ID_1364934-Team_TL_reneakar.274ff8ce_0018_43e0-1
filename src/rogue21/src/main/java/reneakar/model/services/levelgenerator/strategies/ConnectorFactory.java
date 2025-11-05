package reneakar.model.services.levelgenerator.strategies;

import reneakar.model.services.levelgenerator.algorithms.connectors.KruskalConnector;
import reneakar.model.services.levelgenerator.algorithms.connectors.PrimConnector;
import reneakar.model.services.levelgenerator.algorithms.connectors.RoomConnector;
import reneakar.model.services.levelgenerator.algorithms.connectors.SimpleConnector;

public class ConnectorFactory {
  public static RoomConnector createConnector(String algorithm) {
    switch (algorithm.toUpperCase()) {
      case "PRIM":
        return new PrimConnector();
      case "KRUSKAL":
        return new KruskalConnector();
      case "SIMPLE":
      default:
        return new SimpleConnector();
    }
  }
}
