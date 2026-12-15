export interface Account {
	id: number
	username: string
	role: string
}

export interface AccountDto {
	id: number
	username: string
	role: number
	password: string
	confirmPassword: string
}