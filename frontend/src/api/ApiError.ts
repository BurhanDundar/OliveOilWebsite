/** Sunucudan (RFC 7807) ya da ağdan gelen hata; mesaj kullanıcıya gösterilebilir. */
export class ApiError extends Error {
  readonly status: number
  /** Alan bazlı doğrulama hataları, ör. { password: '...' }. */
  readonly fieldErrors: Record<string, string>

  constructor(status: number, message: string, fieldErrors: Record<string, string> = {}) {
    super(message)
    this.status = status
    this.fieldErrors = fieldErrors
  }
}

export const getErrorMessage = (error: unknown) =>
  error instanceof ApiError ? error.message : 'Beklenmeyen bir hata oluştu. Lütfen tekrar deneyin.'
