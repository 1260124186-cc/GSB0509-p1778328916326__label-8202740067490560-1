import request from '../utils/request'

export const login = (data) => {
    return request.post('/auth/login', data)
}

export const getStudents = (page = 1, size = 10, keyword = '', classId = '') => {
    return request.get('/students', {
        params: {
            page,
            size,
            keyword,
            classId
        }
    })
}

export const createStudent = (data) => {
    return request.post('/students', data)
}

export const updateStudent = (id, data) => {
    return request.put(`/students/${id}`, data)
}

export const deleteStudent = (id) => {
    return request.delete(`/students/${id}`)
}

export const getClasses = () => {
    return request.get('/classes')
}

export const createClass = (data) => {
    return request.post('/classes', data)
}

export const updateClass = (id, data) => {
    return request.put(`/classes/${id}`, data)
}

export const deleteClass = (id) => {
    return request.delete(`/classes/${id}`)
}
