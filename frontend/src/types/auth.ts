export interface User {
  id: string
  email: string
  fullName: string
  role: 'USER' | 'ADMIN'
}

export interface Credentials {
  email: string
  password: string
}

export interface RegistrationData extends Credentials {
  fullName: string
}
