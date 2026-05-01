package com.sf.app;

import com.sf.domain.Customer;
import com.sf.domain.Depot;
import com.sf.domain.Standstill;
import com.sf.domain.Vehicle;
import com.sf.domain.VehicleRoutingSolution;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class OutputSolution {

    public static void outputToSol(VehicleRoutingSolution solution, String outputPath) throws IOException {
        // 创建输出文件
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputPath))) {
            // 写入实例名称
            writer.write("Instance name: " + solution.getName());
            writer.newLine();

            // 写入目标函数值（总距离）
            long totalDistance = -solution.getScore().getSoftScore();
            writer.write("Cost: " + totalDistance);
            writer.newLine();

            // 写入车辆数量
            writer.write("Vehicles: " + solution.getVehicleList().size());
            writer.newLine();
            writer.newLine();

            // 写入每条路线
            writer.write("Routes:");
            writer.newLine();

            int routeIndex = 1;
            for (Vehicle vehicle : solution.getVehicleList()) {
                Customer standstill = vehicle.getNextCustomer();
                if (standstill != null) {
                    writer.write("Route " + routeIndex + ":");
                    writer.newLine();
                    
                    // 从仓库出发
                    writer.write(vehicle.getDepot().getId() + " ");
                    
                    // 遍历客户
                    while (standstill != null) {
                        writer.write(standstill.getId() + " ");
                        if (standstill instanceof Customer) {
                            standstill = ((Customer) standstill).getNextCustomer();
                        } else {
                            break;
                        }
                    }
                    
                    // 回到仓库
                    writer.write(vehicle.getDepot().getId() + "");
                    writer.newLine();
                    writer.newLine();
                    routeIndex++;
                }
            }

            // 写入求解时间
            writer.write("Solution found at: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            writer.newLine();
        }
    }

    // public static void outputToSol(VehicleRoutingSolution solution, String outputPath) throws IOException {
    //     // 默认输出到 results 目录
    //     outputToSol(solution, outputPath);
    //     System.out.println("Solution saved to: " + outputPath);
    // }
}
