package uk.gov.justice.digital.hmpps.subjectaccessrequesthtmlrenderer.rendering

import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import uk.gov.justice.digital.hmpps.subjectaccessrequesthtmlrenderer.client.ServiceData

private val log = LoggerFactory.getLogger("ServiceResponseSize")

/**
 * Uses the Content-Length header when present, otherwise (e.g. chunked responses) falls back to the size of the
 * re-serialised body, which approximates the JSON returned by the service.
 */
fun responseSizeBytes(response: ResponseEntity<ServiceData>, objectMapper: ObjectMapper): String {
  val contentLength = response.headers.contentLength
  if (contentLength >= 0) return contentLength.toString()

  return try {
    response.body?.let { objectMapper.writeValueAsBytes(it).size.toString() } ?: "0"
  } catch (e: Exception) {
    log.warn("unable to determine service response size", e)
    "unknown"
  }
}
