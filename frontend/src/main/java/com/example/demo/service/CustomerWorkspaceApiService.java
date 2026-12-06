
package com.example.demo.service;

import java.util.ArrayList;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class CustomerWorkspaceApiService {

	private final RestClient backendRestClient;
	private final ObjectMapper objectMapper;

	public CustomerWorkspaceApiService(RestClient backendRestClient, ObjectMapper objectMapper) {

		this.backendRestClient = backendRestClient;
		this.objectMapper = objectMapper;
	}

	private RestClient.RequestHeadersSpec<?> authenticatedGet(String jwt, String endpoint) {

		return backendRestClient.get().uri(endpoint).header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt);
	}

	private JsonNode get(String jwt, String endpoint) {

		String response = authenticatedGet(jwt, endpoint).retrieve().body(String.class);

		return parse(response);
	}

	private JsonNode send(String jwt, String endpoint, org.springframework.http.HttpMethod method, Object body) {

		String response = backendRestClient.method(method).uri(endpoint)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt).contentType(MediaType.APPLICATION_JSON).body(body)
				.retrieve().body(String.class);

		return parse(response);
	}

	private JsonNode parse(String response) {

		if (response == null || response.isBlank()) {
			return objectMapper.createObjectNode();
		}

		try {
			return objectMapper.readTree(response);
		} catch (Exception exception) {
			throw new IllegalStateException("Unable to read the response from KaamConnect.", exception);
		}
	}

	// ---------------------------------------------------------
	// PROFILE
	// ---------------------------------------------------------

	public JsonNode getUserProfile(String jwt) {
		return get(jwt, "/api/users/me");
	}

	public JsonNode getCustomerProfile(String jwt) {
		return get(jwt, "/api/customer/profile");
	}

	public JsonNode updateUserProfile(String jwt, String fullName, String phone) {

		return send(jwt, "/api/users/me", org.springframework.http.HttpMethod.PUT,
				Map.of("fullName", fullName, "phone", phone));
	}

	public JsonNode updateLanguage(String jwt, String preferredLanguage) {

		return send(jwt, "/api/customer/profile", org.springframework.http.HttpMethod.PUT,
				Map.of("preferredLanguage", preferredLanguage));
	}

	// ---------------------------------------------------------
	// PROFILE PHOTO
	// ---------------------------------------------------------

	public JsonNode uploadProfilePhoto(String jwt, byte[] bytes, String filename, String contentType) {

		ByteArrayResource resource = new ByteArrayResource(bytes) {
			@Override
			public String getFilename() {
				return filename;
			}
		};

		HttpHeaders fileHeaders = new HttpHeaders();
		fileHeaders.setContentType(MediaType.parseMediaType(contentType));

		HttpEntity<ByteArrayResource> filePart = new HttpEntity<>(resource, fileHeaders);

		MultiValueMap<String, Object> parts = new LinkedMultiValueMap<>();

		parts.add("file", filePart);

		String response = backendRestClient.post().uri("/api/customer/profile/photo")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt).contentType(MediaType.MULTIPART_FORM_DATA)
				.body(parts).retrieve().body(String.class);

		return parse(response);
	}

	public ResponseEntity<byte[]> getProfilePhoto(String jwt) {

		return backendRestClient.get().uri("/api/customer/profile/photo")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt).retrieve().toEntity(byte[].class);
	}

	public void deleteProfilePhoto(String jwt) {

		backendRestClient.delete().uri("/api/customer/profile/photo").header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt)
				.retrieve().toBodilessEntity();
	}

	// ---------------------------------------------------------
	// SAVED ADDRESSES
	// ---------------------------------------------------------

	public List<JsonNode> getAddresses(String jwt) {

		JsonNode response = get(jwt, "/api/customer/addresses");

		if (!response.isArray()) {
			return List.of();
		}

		return objectMapper.convertValue(response,
				objectMapper.getTypeFactory().constructCollectionType(List.class, JsonNode.class));
	}

	public JsonNode addAddress(String jwt, Map<String, Object> address) {

		return send(jwt, "/api/customer/addresses", org.springframework.http.HttpMethod.POST, address);
	}

	public JsonNode updateAddress(String jwt, Long addressId, Map<String, Object> address) {

		return send(jwt, "/api/customer/addresses/" + addressId, org.springframework.http.HttpMethod.PUT, address);
	}

	public void deleteAddress(String jwt, Long addressId) {

		backendRestClient.delete().uri("/api/customer/addresses/" + addressId)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt).retrieve().toBodilessEntity();
	}

	public JsonNode setDefaultAddress(String jwt, Long addressId) {

		return send(jwt, "/api/customer/addresses/" + addressId + "/default", org.springframework.http.HttpMethod.PATCH,
				Map.of());
	}

	// ---------------------------------------------------------
	// SERVICE LOCATION
	// ---------------------------------------------------------

	public JsonNode getServiceLocation(String jwt) {

		return get(jwt, "/api/customer/service-location");
	}

	public JsonNode selectServiceLocation(String jwt, Long addressId) {

		String response = backendRestClient.patch().uri("/api/customer/service-location/" + addressId)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt).retrieve().body(String.class);

		return parse(response);
	}

	// ---------------------------------------------------------
	// SERVICE CATALOGUE
	// ---------------------------------------------------------

	public JsonNode getDashboardStatistics(String jwt) {
		return get(jwt, "/api/customer/dashboard/statistics");
	}

	public List<JsonNode> getServiceCategories(String jwt) {

		JsonNode response = get(jwt, "/api/customer/catalog/categories");

		if (!response.isArray()) {
			return List.of();
		}

		return objectMapper.convertValue(response,
				objectMapper.getTypeFactory().constructCollectionType(List.class, JsonNode.class));
	}

	public List<JsonNode> getServiceSpecialisations(String jwt, Long categoryId) {

		JsonNode response = get(jwt, "/api/customer/catalog/categories/" + categoryId + "/specialisations");

		if (!response.isArray()) {
			return List.of();
		}

		return objectMapper.convertValue(response,
				objectMapper.getTypeFactory().constructCollectionType(List.class, JsonNode.class));
	}

	public JsonNode getServiceSpecialisationById(String jwt, Long specialisationId) {

		if (specialisationId == null || specialisationId <= 0) {
			throw new IllegalArgumentException("Invalid specialisation ID.");
		}

		// Step 1: Fetch all active service categories.
		List<JsonNode> categories = getServiceCategories(jwt);

		// Step 2: Search each category for the requested specialisation.
		for (JsonNode category : categories) {

			Long categoryId = category.hasNonNull("categoryId") ? category.get("categoryId").asLong() : null;

			if (categoryId == null) {
				continue;
			}

			// Step 3: Fetch specialisations belonging to this category.
			List<JsonNode> specialisations = getServiceSpecialisations(jwt, categoryId);

			// Step 4: Find the requested specialisation.
			for (JsonNode specialisation : specialisations) {

				if (specialisation.hasNonNull("specialisationId")
						&& specialisation.get("specialisationId").asLong() == specialisationId) {

					return specialisation;
				}
			}
		}

		// Step 5: Return null if the service was not found.
		return null;

	}

	public JsonNode discoverProfessionals(String jwt, Long specialisationId, LocalDate date, Integer minExperience,
			Integer maxExperience, Boolean availableOnly, String sortBy, Integer page, Integer size) {

		UriComponentsBuilder builder = UriComponentsBuilder.fromPath("/api/customer/discovery/workers")
				.queryParam("specialisationId", specialisationId).queryParam("date", date).queryParam("sortBy", sortBy)
				.queryParam("page", page).queryParam("size", size);

		if (minExperience != null) {
			builder.queryParam("minExperience", minExperience);
		}

		if (maxExperience != null) {
			builder.queryParam("maxExperience", maxExperience);
		}

		if (availableOnly != null) {
			builder.queryParam("availableOnly", availableOnly);
		}

		String endpoint = builder.build().encode().toUriString();

		String response = backendRestClient.get().uri(endpoint).header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt)
				.retrieve().body(String.class);

		return parse(response);
	}

	// ---------------------------------------------------------
	// CUSTOMER BOOKINGS
	// ---------------------------------------------------------

	/**
	 * Get the inspection fee quotation before booking.
	 *
	 * Backend: POST /api/customer/bookings/inspection-fee
	 */
	public JsonNode getInspectionFeeQuote(String jwt, Long workerProfileId, Long specialisationId) {

		Map<String, Object> request = Map.of("workerProfileId", workerProfileId, "specialisationId", specialisationId);

		return send(jwt, "/api/customer/bookings/inspection-fee", org.springframework.http.HttpMethod.POST, request);
	}

	/**
	 * Create a customer booking after the customer accepts the inspection fee.
	 *
	 * Backend: POST /api/customer/bookings
	 */
	public JsonNode createCustomerBooking(String jwt, Map<String, Object> bookingRequest) {

		return send(jwt, "/api/customer/bookings", org.springframework.http.HttpMethod.POST, bookingRequest);
	}

	/**
	 * Get paginated customer booking history.
	 *
	 * Backend: GET /api/customer/bookings
	 */
	public JsonNode getCustomerBookings(String jwt, int page, int size) {

		String endpoint = UriComponentsBuilder.fromPath("/api/customer/bookings").queryParam("page", page)
				.queryParam("size", size).build().encode().toUriString();

		return get(jwt, endpoint);
	}

	/**
	 * Get one booking by its ID.
	 *
	 * Backend: GET /api/customer/bookings/{bookingId}
	 */
	public JsonNode getCustomerBookingById(String jwt, Long bookingId) {
		return get(jwt, "/api/customer/bookings/" + bookingId);
	}

	public JsonNode updateCustomerContactSharingConsent(
			String jwt, Long bookingId, boolean consent) {
		return send(jwt,
				"/api/customer/bookings/" + bookingId
						+ "/contact-sharing-consent",
				org.springframework.http.HttpMethod.PATCH,
				Map.of("consent", consent));
	}

	public ResponseEntity<byte[]> getBookedProfessionalPhoto(
			String jwt, Long bookingId) {
		return backendRestClient.get()
				.uri("/api/customer/bookings/" + bookingId
						+ "/professional/photo")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt)
				.retrieve()
				.toEntity(byte[].class);
	}

	/**
	 * Cancel a customer booking.
	 *
	 * Backend: PATCH /api/customer/bookings/{bookingId}/cancel
	 */
	public JsonNode cancelCustomerBooking(String jwt, Long bookingId, String cancellationReason) {

		Map<String, Object> request = Map.of("cancellationReason", cancellationReason);

		return send(jwt, "/api/customer/bookings/" + bookingId + "/cancel", org.springframework.http.HttpMethod.PATCH,
				request);
	}

	/**
	 * Submit a customer rescheduling proposal.
	 *
	 * Backend: POST /api/customer/bookings/{bookingId}/reschedule
	 */
	public JsonNode requestCustomerBookingReschedule(String jwt, Long bookingId, Map<String, Object> request) {

		return send(jwt, "/api/customer/bookings/" + bookingId + "/reschedule",
				org.springframework.http.HttpMethod.POST, request);
	}

	/**
	 * Approve or reject a worker's rescheduling proposal.
	 *
	 * Backend: PATCH /api/customer/bookings/{bookingId}/reschedule/respond
	 */
	public JsonNode respondToWorkerBookingReschedule(String jwt, Long bookingId, Map<String, Object> request) {

		return send(jwt, "/api/customer/bookings/" + bookingId + "/reschedule/respond",
				org.springframework.http.HttpMethod.PATCH, request);
	}

	// ---------------------------------------------------------
	// NOTIFICATION PREFERENCES
	// ---------------------------------------------------------

	public JsonNode getNotificationPreferences(String jwt) {

		return get(jwt, "/api/customer/notification-preferences");
	}

	public JsonNode updateNotificationPreferences(String jwt, boolean bookingUpdates, boolean quotationUpdates,
			boolean promotionalUpdates) {

		return send(jwt, "/api/customer/notification-preferences", org.springframework.http.HttpMethod.PUT,
				Map.of("bookingUpdates", bookingUpdates, "quotationUpdates", quotationUpdates, "promotionalUpdates",
						promotionalUpdates));
	}

	// ---------------------------------------------------------
	// ACCOUNT
	// ---------------------------------------------------------

	public JsonNode getAccount(String jwt) {

		return get(jwt, "/api/customer/account");
	}

	public JsonNode deactivateAccount(String jwt, String password) {

		return send(jwt, "/api/customer/account/deactivate", org.springframework.http.HttpMethod.PATCH,
				Map.of("password", password));
	}

	public String createOpportunity(String jwt, Map<String, Object> request) {

		return backendRestClient.post().uri("/api/customer/opportunities")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt).contentType(MediaType.APPLICATION_JSON)
				.body(request).retrieve().body(String.class);
	}

	public JsonNode getCustomerOpportunities(String jwt) {

		return get(jwt, "/api/customer/opportunities");
	}

	public String uploadOpportunityPhotos(String jwt, Long opportunityId, List<MultipartFile> files)
			throws java.io.IOException {

		MultiValueMap<String, Object> parts = new LinkedMultiValueMap<>();

		for (MultipartFile file : files) {

			ByteArrayResource resource = new ByteArrayResource(file.getBytes()) {

				@Override
				public String getFilename() {
					return file.getOriginalFilename();
				}
			};

			HttpHeaders fileHeaders = new HttpHeaders();

			fileHeaders.setContentType(MediaType.parseMediaType(file.getContentType()));

			parts.add("files", new HttpEntity<>(resource, fileHeaders));
		}

		return backendRestClient.post().uri("/api/customer/opportunities/" + opportunityId + "/photos")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt).contentType(MediaType.MULTIPART_FORM_DATA)
				.body(parts).retrieve().body(String.class);
	}
//=========================================================
//CUSTOMER JOB MANAGEMENT — PHASE 2
//=========================================================

	public JsonNode getCustomerOpportunity(String jwt, Long opportunityId) {

		return get(jwt, "/api/customer/opportunities/" + opportunityId);
	}

	public JsonNode getOpportunityPhotos(String jwt, Long opportunityId) {

		return get(jwt, "/api/customer/opportunities/" + opportunityId + "/photos");
	}

	public JsonNode getOpportunityInterests(String jwt, Long opportunityId) {

		return get(jwt, "/api/customer/opportunities/" + opportunityId + "/interests");
	}

	public JsonNode getOpportunityInspectionFee(String jwt, Long opportunityId) {
		return get(jwt, "/api/customer/opportunities/" + opportunityId + "/inspection-fee");
	}

	public JsonNode getOpportunityAvailability(
			String jwt, Long opportunityId, String date) {
		String endpoint = UriComponentsBuilder
				.fromPath("/api/customer/opportunities/" + opportunityId + "/availability")
				.queryParam("date", date)
				.build()
				.encode()
				.toUriString();
		return get(jwt, endpoint);
	}

	public JsonNode createOpportunityInspectionBooking(
			String jwt, Long opportunityId, Map<String, Object> request) {
		return send(jwt,
				"/api/customer/opportunities/" + opportunityId + "/inspection-booking",
				org.springframework.http.HttpMethod.POST,
				request);
	}

	public JsonNode updateOpportunity(String jwt, Long opportunityId, Map<String, Object> request) {

		return send(jwt, "/api/customer/opportunities/" + opportunityId, org.springframework.http.HttpMethod.PUT,
				request);
	}

	public JsonNode closeOpportunity(String jwt, Long opportunityId) {

		return send(jwt, "/api/customer/opportunities/" + opportunityId + "/close",
				org.springframework.http.HttpMethod.PATCH, Map.of());
	}

	public JsonNode acceptOpportunityInterest(String jwt, Long opportunityId, Long interestId) {

		return send(jwt, "/api/customer/opportunities/" + opportunityId + "/interests/" + interestId + "/accept",
				org.springframework.http.HttpMethod.PATCH, Map.of());
	}

	public JsonNode rejectOpportunityInterest(String jwt, Long opportunityId, Long interestId) {

		return send(jwt, "/api/customer/opportunities/" + opportunityId + "/interests/" + interestId + "/reject",
				org.springframework.http.HttpMethod.PATCH, Map.of());
	}

	public ResponseEntity<byte[]> getOpportunityPhoto(String jwt, Long opportunityId, Long photoId) {

		return backendRestClient.get().uri("/api/customer/opportunities/" + opportunityId + "/photos/" + photoId)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt).retrieve().toEntity(byte[].class);
	}

	public JsonNode repostExpiredOpportunity(String jwt, Long opportunityId, Map<String, Object> request) {

		return send(jwt, "/api/customer/opportunities/" + opportunityId + "/repost",
				org.springframework.http.HttpMethod.POST, request);
	}

//---------------------------------------------------------
//CUSTOMER INSPECTIONS
//---------------------------------------------------------

	/**
	 * Get paginated customer inspection history.
	 *
	 * Backend: GET /api/customer/inspections?page=0&size=10
	 */
	public JsonNode getCustomerInspections(String jwt, int page, int size) {

		String endpoint = UriComponentsBuilder.fromPath("/api/customer/inspections").queryParam("page", page)
				.queryParam("size", size).build().encode().toUriString();

		return get(jwt, endpoint);
	}

	/**
	 * Get one customer inspection.
	 *
	 * Backend: GET /api/customer/inspections/{inspectionId}
	 */
	public JsonNode getCustomerInspectionById(String jwt, Long inspectionId) {

		return get(jwt, "/api/customer/inspections/" + inspectionId);
	}
	
	// ---------------------------------------------------------
	// CUSTOMER QUOTATIONS
	// ---------------------------------------------------------

	public JsonNode getCustomerQuotations(String jwt) {
	    return get(jwt, "/api/customer/quotations");
	}

	public JsonNode getCustomerQuotationById(String jwt, Long quotationId) {
	    return get(jwt, "/api/customer/quotations/" + quotationId);
	}

	public JsonNode getCustomerQuotationHistory(String jwt, Long inspectionId) {
	    return get(jwt,
	            "/api/customer/quotations/inspection/" + inspectionId + "/history");
	}

	public JsonNode approveCustomerQuotation(String jwt, Long quotationId) {
	    String response = backendRestClient.post()
	            .uri("/api/customer/quotations/" + quotationId + "/approve")
	            .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt)
	            .retrieve()
	            .body(String.class);
	    return parse(response);
	}

	public JsonNode rejectCustomerQuotation(
	        String jwt, Long quotationId, String reason) {

	    return send(
	            jwt,
	            "/api/customer/quotations/" + quotationId + "/reject",
	            org.springframework.http.HttpMethod.POST,
	            Map.of("reason", reason)
	    );
	}

	public JsonNode requestCustomerQuotationRevision(
	        String jwt, Long quotationId, String reason) {

	    return send(
	            jwt,
	            "/api/customer/quotations/" + quotationId + "/request-revision",
	            org.springframework.http.HttpMethod.POST,
	            Map.of("reason", reason)
	    );
	}
	
	// =========================================================
	// CUSTOMER REPAIR JOBS
	// =========================================================

	public JsonNode getCustomerRepairJobs(String jwt) {
	    return get(jwt, "/api/customer/jobs");
	}

	public JsonNode getCustomerRepairJob(String jwt, Long jobId) {
	    return get(jwt, "/api/customer/jobs/" + jobId);
	}

	public JsonNode getCustomerRepairJobProgress(String jwt, Long jobId) {
	    return get(jwt, "/api/customer/jobs/" + jobId + "/progress");
	}

	public JsonNode decideCustomerRepairWork(
	        String jwt,
	        Long jobId,
	        Map<String, Object> request) {

	    return send(
	            jwt,
	            "/api/customer/jobs/" + jobId + "/work-decision",
	            org.springframework.http.HttpMethod.PATCH,
	            request
	    );
	}

	public JsonNode confirmCustomerRepairPayment(
	        String jwt,
	        Long jobId,
	        Map<String, Object> request) {

	    return send(
	            jwt,
	            "/api/customer/jobs/" + jobId + "/payment-confirmation",
	            org.springframework.http.HttpMethod.POST,
	            request
	    );
	}

	public Map<String, Object> generateCustomerRepairOtp(String jwt, Long jobId) {

	    JsonNode response = send(
	            jwt,
	            "/api/customer/jobs/" + jobId + "/generate-otp",
	            org.springframework.http.HttpMethod.POST,
	            Map.of()
	    );
	    return objectMapper.convertValue(
	            response, new TypeReference<Map<String, Object>>() {});
	}

	public JsonNode confirmCustomerRepairCompletion(String jwt, Long jobId) {

	    return send(
	            jwt,
	            "/api/customer/jobs/" + jobId + "/confirm-completion",
	            org.springframework.http.HttpMethod.PATCH,
	            Map.of()
	    );
	}

	// =========================================================
	// CUSTOMER REVIEWS
	// =========================================================

	public JsonNode submitCustomerJobReview(
	        String jwt,
	        Long jobId,
	        Map<String, Object> request) {

	    return send(
	            jwt,
	            "/api/customer/reviews/jobs/" + jobId,
	            org.springframework.http.HttpMethod.POST,
	            request
	    );
	}

	public JsonNode getCustomerReviews(String jwt) {
	    return get(jwt, "/api/customer/reviews");
	}

	public JsonNode getWorkerReviewSummary(String jwt, Long workerProfileId) {
		return get(jwt, "/api/workers/" + workerProfileId + "/reviews");
	}

	public JsonNode getCustomerComplaints(String jwt) {
		return get(jwt, "/api/customer/complaints");
	}

	public JsonNode createCustomerComplaint(
			String jwt,
			Long jobId,
			Map<String, Object> request) {
		return send(jwt, "/api/customer/complaints/jobs/" + jobId,
				org.springframework.http.HttpMethod.POST, request);
	}

	public JsonNode getCustomerInspectionFeePayment(
			String jwt,
			Long bookingId) {
		return get(jwt, "/api/customer/jobs/bookings/"
				+ bookingId + "/inspection-fee-payment");
	}

	public JsonNode confirmCustomerInspectionFeePayment(
			String jwt,
			Long bookingId,
			Map<String, Object> request) {
		return send(jwt, "/api/customer/jobs/bookings/"
				+ bookingId + "/inspection-fee-payment",
				org.springframework.http.HttpMethod.POST, request);
	}

	public JsonNode getCustomerMaterialBills(String jwt, Long jobId) {
		return get(jwt, "/api/customer/material-bills/jobs/" + jobId);
	}

	public ResponseEntity<byte[]> downloadCustomerMaterialBill(
			String jwt,
			Long materialBillId) {
		return backendRestClient.get()
				.uri("/api/customer/material-bills/" + materialBillId + "/download")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt)
				.retrieve()
				.toEntity(byte[].class);
	}
}