package exception;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TestException {

  public static void main(String[] args) {

    try {
      executeTask();
    } catch (Error e) {
      log.error("Serious task failure", e);
      throw e; // Preserve the original failure
    }
  }

  private static void executeTask() throws Error {}
}
