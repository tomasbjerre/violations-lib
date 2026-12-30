package se.bjurr.violations.lib;

import static org.assertj.core.api.Assertions.assertThat;
import static se.bjurr.violations.lib.TestUtils.getRootFolder;
import static se.bjurr.violations.lib.ViolationsApi.violationsApi;
import static se.bjurr.violations.lib.model.SEVERITY.ERROR;
import static se.bjurr.violations.lib.reports.Parser.YAMLLINT;

import java.util.ArrayList;
import java.util.Set;
import org.junit.jupiter.api.Test;
import se.bjurr.violations.lib.model.Violation;

public class YAMLlintTest {
  @Test
  public void testThatViolationsCanBeParsed() {
    final String rootFolder = getRootFolder();

    final Set<Violation> actual =
        violationsApi() //
            .withPattern(".*/yamllint/.*\\.txt$") //
            .inFolder(rootFolder) //
            .findAll(YAMLLINT) //
            .violations();

    final Violation violation0 = new ArrayList<>(actual).get(0);
    assertThat(violation0.getMessage()) //
        .isEqualTo("syntax error: expected '<document start>', but found '<block mapping start>'");
    assertThat(violation0.getFile()) //
        .isEqualTo("./molecule-default/create.yml");
    assertThat(violation0.getSeverity()) //
        .isEqualTo(ERROR);
    assertThat(violation0.getRule()) //
        .isEqualTo("");

    assertThat(actual) //
        .hasSize(4);
  }

  @Test
  public void testThatParenthesesInMessageAreNotTheRule() throws Exception {
    final String report =
        "a.yml:1:81: [error] line too long (103 > 80 characters) (line-length)\n"
            + "a.yml:5:1: [error] too many blank lines (4 > 2) (empty-lines)\r\n"
            + "a.yml:9:7: [error] trailing spaces (trailing-spaces)\n";

    final Set<Violation> actual = YAMLLINT.getViolationsParser().parseReportOutput(report, null);

    assertThat(actual) //
        .extracting(Violation::getMessage) //
        .containsExactlyInAnyOrder(
            "line too long (103 > 80 characters)",
            "too many blank lines (4 > 2)",
            "trailing spaces");
    assertThat(actual) //
        .extracting(Violation::getRule) //
        .containsExactlyInAnyOrder("line-length", "empty-lines", "trailing-spaces");
  }
}
