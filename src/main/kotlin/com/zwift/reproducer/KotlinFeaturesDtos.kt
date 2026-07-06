package com.zwift.reproducer

/**
 * Demonstrates features that jackson-module-kotlin handles:
 * - Default parameter values
 * - Non-nullable types
 * - Nullable types
 * - Boolean "is" prefix
 */

data class PersonWithDefaults(
    val name: String,
    val age: Int = 0,
    val active: Boolean = true,
    val email: String? = null
)

data class UserWithNullability(
    val id: String,           // Non-nullable
    val email: String?,       // Nullable
    val phone: String? = null // Nullable with default
)

data class StatusWithIsPrefix(
    val isActive: Boolean,
    val isEligible: Boolean,
    val name: String
)

data class ComplexDto(
    val name: String,
    val count: Int = 100,
    val isEnabled: Boolean = true,
    val tags: List<String> = emptyList(),
    val metadata: Map<String, String>? = null
)
