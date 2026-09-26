export function hasPermission(
  userPermissions: readonly string[],
  required: string | readonly string[]
): boolean {
  const values = Array.isArray(required) ? required : [required]
  return values.every((item) => userPermissions.includes(item))
}
