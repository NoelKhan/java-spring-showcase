import axios from 'axios';

// The API's error message, if the request failed with one.
export const apiErrorMessage = (err: unknown): string | undefined =>
  axios.isAxiosError<{ message?: string }>(err) ? err.response?.data?.message : undefined;
