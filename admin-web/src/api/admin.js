import { http } from './http'

export async function adminLogin(username, password) {
  const { data } = await http.post('/api/admin/auth/login', { username, password })
  return data
}

export async function listUsers(page, size) {
  const { data } = await http.get('/api/admin/users', { params: { page, size } })
  return data
}

export async function deleteUser(id) {
  await http.delete(`/api/admin/users/${id}`)
}

export async function listCourses(page, size) {
  const { data } = await http.get('/api/admin/courses', { params: { page, size } })
  return data
}

export async function deleteCourse(id) {
  await http.delete(`/api/admin/courses/${id}`)
}

export async function listNotes(page, size) {
  const { data } = await http.get('/api/admin/notes', { params: { page, size } })
  return data
}

export async function deleteNote(id) {
  await http.delete(`/api/admin/notes/${id}`)
}

export async function listMedia(page, size) {
  const { data } = await http.get('/api/admin/media', { params: { page, size } })
  return data
}

export async function deleteMedia(id) {
  await http.delete(`/api/admin/media/${id}`)
}

