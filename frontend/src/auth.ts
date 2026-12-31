export function getRole(): string | null {
  const jwt = sessionStorage.getItem('jwt')

  if (!jwt) {
    return null
  }

  return JSON.parse(atob(jwt.split('.')[1].replace(/-/g, '+').replace(/_/g, '/'))).role
}