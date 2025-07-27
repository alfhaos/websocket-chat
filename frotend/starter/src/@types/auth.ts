export type SignInCredential = {
    name: string
    password: string
}

export type SignInResponse = {
    token: string
    user: {
        userId: string
        userName: string
        authority: string[]
        avatar: string
        name: string
    }
}

export type SignUpResponse = SignInResponse

export type SignUpCredential = {
    userName: string
    name: string
    password: string
}

export type ForgotPassword = {
    name: string
}

export type ResetPassword = {
    password: string
}

export type AuthRequestStatus = 'success' | 'failed' | ''

export type AuthResult = Promise<{
    status: AuthRequestStatus
    message: string
    data:{userId: string
    userName: string}
}>

export type User = {
    userId?: string | null
    avatar?: string | null
    userName?: string | null
    name?: string | null
    authority?: string[]
}

export type Token = {
    accessToken: string
    refereshToken?: string
}

export type OauthSignInCallbackPayload = {
    onSignIn: (tokens: Token, user?: User) => void
    redirect: () => void
}
