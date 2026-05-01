package com.sf.app;

import com.sf.domain.Customer;
import com.sf.domain.Depot;
import com.sf.domain.Vehicle;
import com.sf.domain.VehicleRoutingSolution;
import com.sf.domain.location.AirLocation;
import com.sf.domain.location.Location;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

public class InitSolution {
    List<LocationInfo> locationInfoList;
    List<Location> locationList;
    List<Customer> customerList;
    List<Vehicle> vehicleList;
    List<Depot> depotList;

    public InitSolution() {
        locationInfoList = new ArrayList<>();
        locationList = new ArrayList<>();
        customerList = new ArrayList<>();
        vehicleList = new ArrayList<>();
        depotList = new ArrayList<>();
    }

    public VehicleRoutingSolution createSolution(String name, String path) throws FileNotFoundException {
        VehicleRoutingSolution solution = new VehicleRoutingSolution();
        solution.setId(0L);
        solution.setName(name);

        getInfoFromTxt(path);
        solution.setLocationList(locationList);
        solution.setDepotList(depotList);
        solution.setVehicleList(vehicleList);
        solution.setCustomerList(customerList);
        return solution;
    }

    private void getInfoFromTxt(String path) throws FileNotFoundException {
        ClassLoader classLoader = getClass().getClassLoader();
        java.net.URL resource = classLoader.getResource(path);

        Scanner sc;
        try {
            sc = new Scanner(resource.openStream());
        } catch (java.io.IOException e) {
            throw new FileNotFoundException("无法打开资源流: " + path);
        }

        int vehicleNum = sc.nextInt();
        int capacity = sc.nextInt();

        int lineNum = 0;
        while (sc.hasNextInt()){
            int taskNum = sc.nextInt();
            int x = sc.nextInt();
            int y = sc.nextInt();
            int demand = sc.nextInt();
            int startTime = sc.nextInt();
            int endTime = sc.nextInt();
            int serviceDuration = sc.nextInt();

            LocationInfo locationInfo = new LocationInfo(x, y);
            AirLocation location = null;
            if (!locationInfoList.contains(locationInfo)){
                locationInfoList.add(locationInfo);
                location = new AirLocation(lineNum, x, y);
                location.setName("id: " + lineNum + ", x: " + x + ", y: " + y);
                locationList.add(location);
            }
            else {
                for (Location temp : locationList){
                    if (temp.getLatitude() == x && temp.getLongitude() == y){
                        location = (AirLocation) temp;
                        break;
                    }
                }
            }

            if (taskNum == 0){
                Depot depot = new Depot(lineNum, location, startTime*1000, endTime*1000);
                depotList.add(depot);
                for (int i=0; i<vehicleNum; i++){
                    Vehicle vehicle = new Vehicle();
                    vehicle.setId((long)i);
                    vehicle.setCapacity(capacity);
                    vehicle.setDepot(depot);
                    vehicleList.add(vehicle);
                }
            }
            else {
                Customer customer = new Customer((long) lineNum, location, demand,
                        startTime*1000, endTime*1000, serviceDuration*1000);
                customerList.add(customer);
            }
            lineNum++;
        }
        sc.close();
    }

    private class LocationInfo {
        Integer x;
        Integer y;

        public LocationInfo(Integer x, Integer y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            LocationInfo that = (LocationInfo) o;
            return Objects.equals(x, that.x) &&
                    Objects.equals(y, that.y);
        }

        @Override
        public int hashCode() {
            return Objects.hash(x, y);
        }
    }

}
