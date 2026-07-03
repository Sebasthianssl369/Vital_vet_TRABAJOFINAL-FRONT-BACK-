// src/services/veterinariosService.js

import { API_BASE_URL } from './apiConfig'

const API_URL = `${API_BASE_URL}/veterinarios`

const HORARIOS_DEFAULT = '09:00, 10:30, 12:00'

const convertirHorariosAArray = (horarios) => {
  if (Array.isArray(horarios)) {
    return horarios.map(h => String(h).trim()).filter(Boolean)
  }

  if (typeof horarios === 'string') {
    return horarios.split(',').map(h => h.trim()).filter(Boolean)
  }

  return HORARIOS_DEFAULT.split(',').map(h => h.trim())
}

const convertirHorariosATexto = (horarios) => {
  return convertirHorariosAArray(horarios).join(', ')
}

const normalizarVeterinario = (v) => {
  const horariosTexto = convertirHorariosATexto(v.horarios || HORARIOS_DEFAULT)

  return {
    ...v,

    id_veterinario: v.idVeterinario ?? v.id_veterinario,
    idVeterinario: v.idVeterinario ?? v.id_veterinario,

    nombre: v.nombre || '',
    apellido: v.apellido || '',
    especialidad: v.especialidad || 'Medicina general',
    telefono: v.telefono || '',
    email: v.email || '',
    cmp: v.cmp || '',
    foto: v.foto || 'ðŸ©º',
    estado: v.estado || 'Activo',

    // Importante: texto para editar, array para mostrar chips
    horarios: horariosTexto,
    horariosArray: convertirHorariosAArray(horariosTexto),

    citasAsignadas: v.citasAsignadas ?? 0
  }
}

const normalizarVeterinarios = (data) => {
  return Array.isArray(data) ? data.map(normalizarVeterinario) : []
}

const prepararVeterinarioParaBackend = (data) => {
  return {
    nombre: data.nombre,
    apellido: data.apellido,
    especialidad: data.especialidad,
    telefono: data.telefono || '',
    email: data.email || '',
    cmp: data.cmp || '',
    foto: data.foto || 'ðŸ©º',
    estado: data.estado || 'Activo',

    // Esto es lo que se guarda en veterinarios.horarios
    horarios: convertirHorariosATexto(data.horarios || HORARIOS_DEFAULT)
  }
}

const manejarError = async (response, mensajeDefault) => {
  let data = null

  try {
    data = await response.json()
  } catch {
    data = null
  }

  if (!response.ok) {
    throw new Error(data?.message || mensajeDefault)
  }

  return data
}

export const getVeterinarios = async () => {
  const response = await fetch(API_URL)
  const data = await manejarError(response, 'No se pudieron cargar los veterinarios.')
  return normalizarVeterinarios(data)
}

export const getVeterinariosActivos = async () => {
  const response = await fetch(`${API_URL}/activos`)
  const data = await manejarError(response, 'No se pudieron cargar los veterinarios activos.')
  return normalizarVeterinarios(data)
}

export const getVeterinarioById = async (id_veterinario) => {
  const response = await fetch(`${API_URL}/${id_veterinario}`)
  const data = await manejarError(response, 'No se pudo cargar el veterinario.')
  return normalizarVeterinario(data)
}

export const crearVeterinario = async (data) => {
  if (!data.nombre || !data.apellido || !data.especialidad) {
    throw new Error('Nombre, apellido y especialidad son obligatorios.')
  }

  const payload = prepararVeterinarioParaBackend(data)

  console.log('CREANDO VETERINARIO - PAYLOAD:', payload)

  const response = await fetch(API_URL, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify(payload)
  })

  const result = await manejarError(response, 'No se pudo registrar el veterinario.')
  return normalizarVeterinario(result)
}

export const actualizarVeterinario = async (id_veterinario, data) => {
  const payload = prepararVeterinarioParaBackend(data)

  console.log('EDITANDO VETERINARIO ID:', id_veterinario)
  console.log('PAYLOAD ENVIADO:', payload)

  const response = await fetch(`${API_URL}/${id_veterinario}`, {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify(payload)
  })

  const result = await manejarError(response, 'No se pudo actualizar el veterinario.')

  console.log('RESPUESTA BACKEND:', result)

  return normalizarVeterinario(result)
}

export const cambiarEstadoVeterinario = async (id_veterinario, estado) => {
  const veterinarioActual = {
    ...(await getVeterinarioById(id_veterinario)),
    estado
  }

  const actualizado = await actualizarVeterinario(id_veterinario, veterinarioActual)

  return {
    ...actualizado,
    id_veterinario,
    idVeterinario: id_veterinario,
    estado
  }
}

export const eliminarVeterinario = async (id_veterinario) => {
  const response = await fetch(`${API_URL}/${id_veterinario}`, {
    method: 'DELETE'
  })

  const result = await manejarError(response, 'No se pudo eliminar el veterinario.')

  return {
    id_veterinario,
    idVeterinario: id_veterinario,
    eliminado: true,
    message: result.message
  }
}


