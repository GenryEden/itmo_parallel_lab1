package org.itmo;

import org.openjdk.jcstress.annotations.*;
import org.openjdk.jcstress.infra.results.I_Result;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.atomic.AtomicInteger;

@JCStressTest
@Outcome(id = "0", expect = Expect.ACCEPTABLE, desc = "Все вершины посещены однократно")
@State
public class JCBFSTest {
    private final int GRAPH_SIZE = 100;
    private Graph graph = new RandomGraphGenerator().generateGraph(new Random(42), GRAPH_SIZE, 200);
    private List<AtomicInteger> visCnt;
    private volatile boolean finished = false;

    @Actor public void actor1() {
        visCnt = new ArrayList<>(GRAPH_SIZE);
        for (int i = 0; i < GRAPH_SIZE; i++) {
            visCnt.add(new AtomicInteger(0));
        }
        try {
            graph.onVisit = (i) -> {
                visCnt.get(i).incrementAndGet();
                return null;
            };
            graph.MIN_VERTICES_PER_THREAD = 0;
            graph.parallelBFSInt(0);
        } catch (InterruptedException | BrokenBarrierException e) {
            throw new RuntimeException(e);
        }
        finished = true;
    }
    
    @Actor public void actor2() { 
        executor();
    }
    
    @Actor public void actor3() { 
        executor();
    }
    
    @Actor public void actor4() { 
        executor();
    }
    
    @Actor public void actor5() { 
        executor();
    }

    private void executor() {
        while (!finished) {
            Runnable task = graph.runnables.poll();
            if (task != null) {
                task.run();
            }
        }
    }

    @Arbiter
    public void arbiter(I_Result r) {
        r.r1 = 0;
        for (int i = 0; i < GRAPH_SIZE; i++) {
            if (visCnt.get(i).get() != 1) {
                r.r1++;
            }
        }
    }
}
