import axios, {
  AxiosError,
  type AxiosInstance,
  type AxiosRequestConfig,
  type InternalAxiosRequestConfig
} from 'axios'

import { clearAccessToken, getAccessToken, setAccessToken } from '../auth/token-store'
import type { ApiResponse } from '../types/api'

interface RetriableRequestConfig extends InternalAxiosRequestConfig {
  _retry?: boolean
}

interface RefreshSessionData {
  accessToken: string
}

export class HttpError extends Error {
  readonly status: number | null
  readonly traceId: string | null

  constructor(message: string, status: number | null, traceId: string | null = null) {
    super(message)
    this.name = 'HttpError'
    this.status = status
    this.traceId = traceId
  }
}

const axiosClient: AxiosInstance = axios.create({
  baseURL: '/api',
  timeout: 15_000,
  withCredentials: true
})

let refreshPromise: Promise<void> | null = null

axiosClient.interceptors.request.use((config) => {
  const token = getAccessToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

function getSafeErrorMessage(status: number): string {
  const messages: Record<number, string> = {
    400: '请求参数有误，请检查后重试',
    401: '登录状态已失效，请重新登录',
    403: '您没有执行此操作的权限',
    404: '请求的资源不存在或已删除',
    409: '数据状态已变化，请刷新后重试',
    429: '操作过于频繁，请稍后再试'
  }
  return messages[status] ?? (status >= 500 ? '服务暂时不可用，请稍后重试' : '请求失败，请重试')
}

function isAuthEndpoint(url: string | undefined): boolean {
  return Boolean(url?.includes('/v1/auth/login') || url?.includes('/v1/auth/refresh'))
}

async function refreshSession(): Promise<void> {
  if (!refreshPromise) {
    refreshPromise = axiosClient
      .post<ApiResponse<RefreshSessionData>>('/v1/auth/refresh', undefined, {
        withCredentials: true
      })
      .then((response) => {
        if (response.data.code !== 'SUCCESS' || !response.data.data) {
          throw new HttpError('登录状态已失效，请重新登录', 401, response.data.traceId)
        }
        setAccessToken(response.data.data.accessToken)
      })
      .catch((error: unknown) => {
        clearAccessToken()
        throw error
      })
      .finally(() => {
        refreshPromise = null
      })
  }
  return refreshPromise
}

async function request<T>(config: AxiosRequestConfig, isNullDataAllowed = false): Promise<T> {
  try {
    const response = await axiosClient.request<ApiResponse<T>>(config)
    const payload = response.data
    if (payload.code !== 'SUCCESS') {
      throw new HttpError(payload.message || '请求失败，请重试', response.status, payload.traceId)
    }
    if (payload.data === null) {
      if (isNullDataAllowed) return null as T
      throw new HttpError(payload.message || '响应数据为空', response.status, payload.traceId)
    }
    return payload.data
  } catch (error: unknown) {
    if (error instanceof HttpError) {
      throw error
    }
    if (!axios.isAxiosError(error)) {
      throw new HttpError('网络异常，请检查连接后重试', null)
    }
    const axiosError = error as AxiosError<ApiResponse<unknown>>
    const status = axiosError.response?.status ?? null
    const requestConfig = axiosError.config as RetriableRequestConfig | undefined
    if (status === 401 && requestConfig && !requestConfig._retry && !isAuthEndpoint(requestConfig.url)) {
      requestConfig._retry = true
      await refreshSession()
      return request<T>(requestConfig)
    }
    const traceId = axiosError.response?.data?.traceId ?? null
    const message = status ? getSafeErrorMessage(status) : '网络异常，请检查连接后重试'
    throw new HttpError(message, status, traceId)
  }
}

export const http = {
  get<T>(url: string, config?: AxiosRequestConfig): Promise<T> {
    return request<T>({ ...config, method: 'GET', url })
  },
  getNullable<T>(url: string, config?: AxiosRequestConfig): Promise<T | null> {
    return request<T>({ ...config, method: 'GET', url }, true) as Promise<T | null>
  },
  post<T>(url: string, data?: unknown, config?: AxiosRequestConfig): Promise<T> {
    return request<T>({ ...config, method: 'POST', url, data })
  },
  async postVoid(url: string, data?: unknown, config?: AxiosRequestConfig): Promise<void> {
    await request<null>({ ...config, method: 'POST', url, data }, true)
  },
  async patchVoid(url: string, data?: unknown, config?: AxiosRequestConfig): Promise<void> {
    await request<null>({ ...config, method: 'PATCH', url, data }, true)
  },
  async putVoid(url: string, data?: unknown, config?: AxiosRequestConfig): Promise<void> {
    await request<null>({ ...config, method: 'PUT', url, data }, true)
  }
}
