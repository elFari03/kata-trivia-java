
package trivia;

import org.junit.Ignore;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Random;

import static org.junit.Assert.assertEquals;

public class GameTest {
    @Test
    public void caracterizationTest() {
        // Corre 10,000 juegos "aleatorios" para ver si la salida del código viejo y nuevo coinciden
        for (int seed = 1; seed < 10_000; seed++) {
            testSeed(seed, false);
        }
    }

    private void testSeed(int seed, boolean printExpected) {
        String expectedOutput = extractOutput(new Random(seed), new GameOld());
        
        // --- NORMALIZACIÓN DEL CÓDIGO LEGADO ---
        // Aquí corregimos los errores ortográficos de GameOld en memoria 
        // para que coincidan con tu código limpio sin tocar el archivo original.
        expectedOutput = expectedOutput.replace("corrent", "correct");
        // ---------------------------------------

        if (printExpected) {
            System.out.println(expectedOutput);
        }
        
        String actualOutput = extractOutput(new Random(seed), new Game());
        
        assertEquals("Change detected for seed " + seed +
                        ". To breakpoint through it, run this seed alone using the (ignored) test below",
            expectedOutput, actualOutput);
    }

    @Test
    @Ignore("enable back and set a particular seed to see the output")
    public void oneSeed() {
        testSeed(1, true);
    }

    private String extractOutput(Random rand, IGame aGame) {
        PrintStream old = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (PrintStream inmemory = new PrintStream(baos)) {
            System.setOut(inmemory);

            aGame.add("Chet");
            aGame.add("Pat");
            aGame.add("Sue");

            boolean notAWinner = false;
            do {
                aGame.roll(rand.nextInt(5) + 1);

                if (rand.nextInt(9) == 7) {
                    notAWinner = aGame.wrongAnswer();
                } else {
                    notAWinner = aGame.handleCorrectAnswer();
                }

            } while (notAWinner);
        } finally {
            System.setOut(old);
        }

        return new String(baos.toByteArray());
    }
}