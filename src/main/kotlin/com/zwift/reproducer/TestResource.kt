package com.zwift.reproducer

import jakarta.ws.rs.*
import jakarta.ws.rs.core.MediaType

@Path("/test")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class TestResource {

    @GET
    @Path("/person-with-defaults")
    fun getPersonWithDefaults(): PersonWithDefaults {
        return PersonWithDefaults(
            name = "John Doe",
            age = 30,
            active = true,
            email = "john@example.com"
        )
    }

    @POST
    @Path("/person-with-defaults")
    fun echoPersonWithDefaults(person: PersonWithDefaults): PersonWithDefaults {
        return person
    }

    @GET
    @Path("/user-with-nullability")
    fun getUserWithNullability(): UserWithNullability {
        return UserWithNullability(
            id = "user123",
            email = "user@example.com",
            phone = null
        )
    }

    @POST
    @Path("/user-with-nullability")
    fun echoUserWithNullability(user: UserWithNullability): UserWithNullability {
        return user
    }

    @GET
    @Path("/status-with-is-prefix")
    fun getStatusWithIsPrefix(): StatusWithIsPrefix {
        return StatusWithIsPrefix(
            isActive = true,
            isEligible = false,
            name = "Test Status"
        )
    }

    @POST
    @Path("/status-with-is-prefix")
    fun echoStatusWithIsPrefix(status: StatusWithIsPrefix): StatusWithIsPrefix {
        return status
    }

    @GET
    @Path("/complex")
    fun getComplex(): ComplexDto {
        return ComplexDto(
            name = "Complex Object",
            count = 42,
            isEnabled = true,
            tags = listOf("tag1", "tag2"),
            metadata = mapOf("key1" to "value1")
        )
    }

    @POST
    @Path("/complex")
    fun echoComplex(dto: ComplexDto): ComplexDto {
        return dto
    }
}
