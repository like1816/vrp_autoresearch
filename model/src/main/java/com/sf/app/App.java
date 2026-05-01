package com.sf.app;

import com.sf.domain.VehicleRoutingSolution;
import org.optaplanner.core.api.domain.solution.Solution;
import org.optaplanner.core.api.solver.Solver;
import org.optaplanner.core.api.solver.SolverFactory;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Hello world!
 *
 */
public class App 
{
    public static void main( String[] args ) throws FileNotFoundException, IOException {
//        -DlogFile="xxxx/log.log"

        InitSolution initSolution = new InitSolution();
        VehicleRoutingSolution solution = initSolution.createSolution("demo",
                "input/C1_2_1.TXT");
        System.out.println("finished");

        SolverFactory<VehicleRoutingSolution> solverFactory = SolverFactory.createFromXmlResource("config.xml");
        Solver<VehicleRoutingSolution> solver = solverFactory.buildSolver();
        VehicleRoutingSolution bestSolution = solver.solve(solution);

        // 输出结果到 SOL 文件
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String outputPath = "model/src/main/resources/results/vrp_demo_" + timestamp + ".sol";
        OutputSolution.outputToSol(bestSolution, outputPath);
    }
}
