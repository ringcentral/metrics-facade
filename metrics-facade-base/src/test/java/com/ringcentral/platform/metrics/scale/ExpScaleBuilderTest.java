package com.ringcentral.platform.metrics.scale;

import org.junit.Test;

import java.util.*;

import static com.ringcentral.platform.metrics.scale.ExpScaleBuilder.exp;
import static java.lang.Math.*;
import static java.util.concurrent.TimeUnit.MICROSECONDS;
import static java.util.concurrent.TimeUnit.MILLISECONDS;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

public class ExpScaleBuilderTest {

    @Test
    public void buildWithTimeUnits() {
        Scale scale = exp().from(1, MILLISECONDS).factor(1.5).steps(8).max(3_375, MICROSECONDS).build();
        Scale expected = exp().from(1_000_000).factor(1.5).steps(8).max(3_375_000).build();

        assertThat(scale.points(), is(expected.points()));
        assertThat(scale.points(), is(List.of(1_000_000L, 1_500_000L, 2_250_000L, 3_375_000L)));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectReversedBoundsAfterConversion() {
        exp().from(2, MILLISECONDS).max(500, MICROSECONDS).build();
    }

    @Test
    public void build() {
        Scale scale = exp().factor(2).withInf().build();
        List<Long> expectedPoints = new ArrayList<>();
        expectedPoints.add(0L);

        for (int i = 0; i < 63; ++i) {
            expectedPoints.add(round(pow(2, i)));
        }

        expectedPoints.add(Long.MAX_VALUE);
        assertThat(scale.points(), is(expectedPoints));

        scale = exp().from(1).factor(2).steps(5).build();
        expectedPoints.add(Long.MAX_VALUE);
        assertThat(scale.points(), is(List.of(1L, 2L, 4L, 8L, 16L, 32L)));
    }
}
