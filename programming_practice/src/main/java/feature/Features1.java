package feature;

public class Features1 {

  sealed interface Vehicle permits Car, Truck, Motorcycle {}

  final class Car implements Vehicle {}
  sealed class Truck implements Vehicle permits Pickup, Lorry {}
  final class Pickup extends Truck {}
  final class Lorry extends Truck {}
  // final class Bus implements Vehicle {}
  non-sealed class Motorcycle implements Vehicle {}

  private void testSwitchPatternMatching(Vehicle vehicle) {
    switch (vehicle) {
      case Car car -> System.out.println("It's a car");
      case Pickup pickup -> System.out.println("It's a pickup truck");
      case Lorry lorry -> System.out.println("It's a lorry");
      case Truck truck -> System.out.println("It's a general truck");
      case Motorcycle motorcycle -> System.out.println("It's a motorcycle");
    }
  }
}
