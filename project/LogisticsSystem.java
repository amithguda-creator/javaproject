 package project;

import java.io.*;
import java.util.*;

// ---------------- CUSTOM EXCEPTION ----------------
class RouteNotFoundException extends Exception {
    public RouteNotFoundException(String msg) {
        super(msg);
    }
}

// ---------------- VEHICLE ABSTRACT CLASS ----------------
abstract class Vehicle {
    String id;
    double mileage;
    double maxLoad;

    public Vehicle(String id, double mileage, double maxLoad) {
        this.id = id;
        this.mileage = mileage;
        this.maxLoad = maxLoad;
    }

    public double getMileage() {
        return mileage;
    }

    public double getMaxLoad() {
        return maxLoad;
    }
}

// ---------------- TRUCK ----------------
class Truck extends Vehicle {
    public Truck(String id) {
        super(id, 6, 10000);
    }
}

// ---------------- VAN ----------------
class Van extends Vehicle {
    public Van(String id) {
        super(id, 12, 3000);
    }
}

// ---------------- ROUTE ----------------
class Route {
    String routeName;
    String destination;
    double distance;

    public Route(String routeName, String destination, double distance) {
        this.routeName = routeName;
        this.destination = destination;
        this.distance = distance;
    }
}

// ---------------- ROUTE PLANNER ----------------
interface RoutePlanner {
    double calculateFuelCost(Route route, Vehicle vehicle, double fuelCostPerLitre);
    double calculateTime(Route route, double avgSpeed);
}

// ---------------- PLANNER IMPLEMENTATION ----------------
class FuelCostPlanner implements RoutePlanner {

    public double calculateFuelCost(Route route, Vehicle vehicle, double fuelCostPerLitre) {
        double fuelUsed = route.distance / vehicle.getMileage();
        return fuelUsed * fuelCostPerLitre;
    }

    public double calculateTime(Route route, double avgSpeed) {
        return route.distance / avgSpeed;
    }
}

// ---------------- FACTORY ----------------
class PlannerFactory {
    public static RoutePlanner getPlanner() {
        return new FuelCostPlanner();
    }
}

// ---------------- MAIN CLASS ----------------
public class LogisticsSystem {

    public static void main(String[] args) throws Exception {

        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        List<Route> routes = new ArrayList<>();
        Map<Route, Double> costMap = new HashMap<>();

        // ---------------- DESTINATION INPUT ----------------
        System.out.print("Enter destination name: ");
        String destination = br.readLine();

        // ---------------- ROUTE INPUT ----------------
        System.out.print("Enter number of routes to destination " + destination + ": ");
        int n = Integer.parseInt(br.readLine());

        BufferedWriter routeWriter = new BufferedWriter(new FileWriter("routes.csv"));
        routeWriter.write("routeName,destination,distance\n");

        for (int i = 0; i < n; i++) {
            System.out.print("Enter route name: ");
            String routeName = br.readLine();

            System.out.print("Enter distance (km): ");
            double distance = Double.parseDouble(br.readLine());

            routes.add(new Route(routeName, destination, distance));
            routeWriter.write(routeName + "," + destination + "," + distance + "\n");
        }
        routeWriter.close();

        if (routes.isEmpty())
            throw new RouteNotFoundException("No routes found!");

        // ---------------- VEHICLE SELECTION ----------------
        System.out.println("\nSelect Vehicle Type:");
        System.out.println("1. Truck (Mileage: 6 km/l, Max Load: 10000 kg)");
        System.out.println("2. Van   (Mileage: 12 km/l, Max Load: 3000 kg)");
        System.out.print("Enter choice: ");
        int choice = Integer.parseInt(br.readLine());

        Vehicle vehicle;
        String vehicleType;

        if (choice == 1) {
            vehicleType = "Truck";
            System.out.print("Enter Truck ID: ");
            vehicle = new Truck(br.readLine());
        } else if (choice == 2) {
            vehicleType = "Van";
            System.out.print("Enter Van ID: ");
            vehicle = new Van(br.readLine());
        } else {
            System.out.println("❌ Invalid choice! Only Truck or Van allowed.");
            return;
        }

        // ---------------- LOAD INPUT ----------------
        System.out.print("Enter load to carry (kg): ");
        double load = Double.parseDouble(br.readLine());

        if (load > vehicle.getMaxLoad()) {
            System.out.println("❌ OVERLOAD!");
            System.out.println("Maximum allowed load: " + vehicle.getMaxLoad() + " kg");
            return;
        }

        // ---------------- OTHER INPUTS ----------------
        System.out.print("Enter fuel cost per litre (₹): ");
        double fuelCostPerLitre = Double.parseDouble(br.readLine());

        System.out.print("Enter average speed (km/h): ");
        double avgSpeed = Double.parseDouble(br.readLine());

        // ---------------- SAVE FLEET DATA ----------------
        BufferedWriter fleetWriter = new BufferedWriter(new FileWriter("fleet.csv"));
        fleetWriter.write("vehicleType,vehicleId,mileage,maxLoad,load,fuelCostPerLitre,avgSpeed\n");
        fleetWriter.write(vehicleType + "," + vehicle.id + "," +
                vehicle.getMileage() + "," + vehicle.getMaxLoad() + "," +
                load + "," + fuelCostPerLitre + "," + avgSpeed + "\n");
        fleetWriter.close();

        // ---------------- CALCULATION ----------------
        RoutePlanner planner = PlannerFactory.getPlanner();

        for (Route r : routes) {
            double cost = planner.calculateFuelCost(r, vehicle, fuelCostPerLitre);
            costMap.put(r, cost);
        }

        // ---------------- BEST ROUTE ----------------
        PriorityQueue<Map.Entry<Route, Double>> pq =
                new PriorityQueue<>(Map.Entry.comparingByValue());
        pq.addAll(costMap.entrySet());

        Map.Entry<Route, Double> bestRoute = pq.poll();
        double time = planner.calculateTime(bestRoute.getKey(), avgSpeed);

        // ---------------- OUTPUT ----------------
        String output =
                "\n----- OPTIMAL TRANSPORT PLAN -----\n" +
                "Destination      : " + destination + "\n" +
                "Vehicle ID       : " + vehicle.id + "\n" +
                "Vehicle Type     : " + vehicleType + "\n" +
                "Mileage          : " + vehicle.getMileage() + " km/l\n" +
                "Max Load         : " + vehicle.getMaxLoad() + " kg\n" +
                "Actual Load      : " + load + " kg\n" +
                "Fuel Cost/Litre  : ₹" + fuelCostPerLitre + "\n" +
                "Average Speed    : " + avgSpeed + " km/h\n" +
                "Best Route       : " + bestRoute.getKey().routeName + "\n" +
                "Distance         : " + bestRoute.getKey().distance + " km\n" +
                "Travel Time      : " + String.format("%.2f", time) + " hrs\n" +
                "Total Cost       : ₹" + String.format("%.2f rupees only", bestRoute.getValue()) + "\n" +
                "---------------------------------\n";

        System.out.println(output);

        BufferedWriter planWriter = new BufferedWriter(new FileWriter("plan.txt"));
        planWriter.write(output);
        planWriter.close();

        System.out.println(" routes.csv saved");
        System.out.println(" fleet.csv saved");
        System.out.println(" plan.txt saved");
    }
}