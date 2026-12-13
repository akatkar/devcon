package com.katkar.devconf.api;

import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * What the Link header on a version 1 response points to: the versions, in plain words.
 */
@RestController
class ApiVersionsController {

	@GetMapping("/api/versions")
	Versions versions() {
		return new Versions("2", List.of(
				new Version("1", "deprecated", ApiVersions.V1_SUNSET.toLocalDate(),
						"Version 1 has an announced sunset of " + ApiVersions.sunsetDay()
								+ ". This demo sends deprecation headers but keeps version 1 available."
								+ " Switch to version 2, which lists every speaker on a session."),
				new Version("2", "current", null, "Lists every speaker on a session.")));
	}

	record Versions(String current, List<Version> versions) {
	}

	record Version(String version, String status, @Nullable LocalDate sunset, String message) {
	}

}
