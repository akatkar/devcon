package com.katkar.devconf.github;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

/**
 * Counts what one refresh did: every call to GitHub (retries included), and the most
 * calls in flight at the same moment. Safe to share across virtual threads.
 */
final class SyncStats {

	private final AtomicInteger calls = new AtomicInteger();

	private final AtomicInteger inFlight = new AtomicInteger();

	private final AtomicInteger peak = new AtomicInteger();

	<T> T call(Supplier<T> call) {
		calls.incrementAndGet();
		peak.accumulateAndGet(inFlight.incrementAndGet(), Math::max);
		try {
			return call.get();
		}
		finally {
			inFlight.decrementAndGet();
		}
	}

	int calls() {
		return calls.get();
	}

	int peak() {
		return peak.get();
	}

}
