package com.hcl.assessment.service;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GradeCalculatorTest {

    private GradeCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new GradeCalculator();
    }

    @ParameterizedTest(name = "Boundary marks={0} should yield grade {1}")
    @CsvSource({
            "0,   F",
            "49,  F",
            "50,  B",
            "74,  B",
            "75,  A",
            "100, A"
    })
    void calculateGradeAtBoundaryMarks(int marks, String expectedGrade) {
        assertThat(calculator.calculateGrade(marks)).isEqualTo(expectedGrade);
    }

    @ParameterizedTest(name = "Boundary marks={0} passing={1}")
    @CsvSource({
            "0,   false",
            "49,  false",
            "50,  true",
            "74,  true",
            "75,  true",
            "100, true"
    })
    void isPassingAtBoundaryMarks(int marks, boolean expectedPassing) {
        assertThat(calculator.isPassing(marks)).isEqualTo(expectedPassing);
    }

    @ParameterizedTest(name = "Out-of-range marks={0} should throw IllegalArgumentException")
    @ValueSource(ints = {-1, -50, 101, 200})
    void calculateGradeRejectsOutOfRangeMarks(int invalidMarks) {
        assertThatThrownBy(() -> calculator.calculateGrade(invalidMarks))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("between 0 and 100");
    }

    @Test
    void calculateAverageRoundsToTwoDecimalPlaces() {
        double avg = calculator.calculateAverage(List.of(70, 81, 90));
        assertThat(avg).isEqualTo(80.33);
    }

    @Test
    void calculateAverageRejectsNullEmptyOrNullEntries() {
        assertThatThrownBy(() -> calculator.calculateAverage(null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> calculator.calculateAverage(List.of()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> calculator.calculateAverage(Arrays.asList(50, null)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
