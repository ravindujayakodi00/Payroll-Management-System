/**
 * Shared kernel: value objects, tenant context, error types. Usable by every module. Must not
 * contain business logic or depend on any other module.
 */
@org.springframework.modulith.ApplicationModule(displayName = "Shared kernel")
package lk.payroll.shared;
