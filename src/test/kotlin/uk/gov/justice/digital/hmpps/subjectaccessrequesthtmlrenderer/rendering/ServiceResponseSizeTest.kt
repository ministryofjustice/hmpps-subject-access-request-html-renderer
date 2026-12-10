package uk.gov.justice.digital.hmpps.subjectaccessrequesthtmlrenderer.rendering

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import uk.gov.justice.digital.hmpps.subjectaccessrequesthtmlrenderer.client.ServiceData
import java.io.OutputStream

class ServiceResponseSizeTest {

  private val objectMapper = jacksonObjectMapper()

  @Test
  fun `uses content length header when present`() {
    val headers = HttpHeaders().apply { contentLength = 1234 }
    val response = ResponseEntity(ServiceData(content = "abc"), headers, HttpStatus.OK)

    assertThat(responseSizeBytes(response, objectMapper)).isEqualTo("1234")
  }

  @Test
  fun `falls back to serialised body size when content length is absent`() {
    val body = ServiceData(content = mapOf("a" to "b"))
    val response = ResponseEntity(body, HttpStatus.OK)

    val expected = objectMapper.writeValueAsBytes(body).size.toString()
    assertThat(responseSizeBytes(response, objectMapper)).isEqualTo(expected)
  }

  @Test
  fun `returns zero when there is no body and no content length`() {
    val response = ResponseEntity<ServiceData>(HttpStatus.OK)

    assertThat(responseSizeBytes(response, objectMapper)).isEqualTo("0")
  }

  @Test
  fun `returns unknown when the body cannot be serialised`() {
    val failingMapper = mock<ObjectMapper>()
    whenever(failingMapper.writeValue(any<OutputStream>(), any())).thenThrow(RuntimeException("boom"))
    val response = ResponseEntity(ServiceData(content = "abc"), HttpStatus.OK)

    assertThat(responseSizeBytes(response, failingMapper)).isEqualTo("unknown")
  }
}
