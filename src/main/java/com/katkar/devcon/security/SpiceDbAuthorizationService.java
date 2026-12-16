package com.katkar.devcon.security;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/** Makes permission checks against the local or configured SpiceDB HTTP API. */
@Service
public class SpiceDbAuthorizationService {

	private final RestClient spiceDbRestClient;

	public SpiceDbAuthorizationService(@Qualifier("spiceDbRestClient") RestClient spiceDbRestClient) {
		this.spiceDbRestClient = spiceDbRestClient;
	}

	/** Returns false when SpiceDB denies access or a permission check fails. */
	public boolean hasAccess(String subjectId, String route) {
		try {
			CheckResponse response = spiceDbRestClient.post()
					.uri("/v1/permissions/check")
					.body(new CheckRequest(new Resource("route", route), "access",
							new Subject(new ObjectReference("user", subjectId))))
					.retrieve()
					.body(CheckResponse.class);
			return response != null && "PERMISSIONSHIP_HAS_PERMISSION".equals(response.permissionship());
		}
		catch (RuntimeException exception) {
			return false;
		}
	}

	private record CheckRequest(Resource resource, String permission, Subject subject) { }
	private record Resource(String objectType, String objectId) { }
	private record Subject(ObjectReference object) { }
	private record ObjectReference(String objectType, String objectId) { }
	private record CheckResponse(@JsonProperty("permissionship") String permissionship) { }
}
