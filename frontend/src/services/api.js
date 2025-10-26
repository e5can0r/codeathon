import axios from 'axios';

const API_BASE_URL = '/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

export const contestAPI = {
  // Get all contests
  getAllContests: () => 
    api.get('/contests'),

  // Join a contest
  joinContest: (contestId, username) => 
    api.post(`/contests/${contestId}/join`, { username }),

  // Get contest details
  getContest: (contestId) => 
    api.get(`/contests/${contestId}`),

  // Get leaderboard
  getLeaderboard: (contestId) => 
    api.get(`/contests/${contestId}/leaderboard`),

  // Submit code
  submitCode: (userId, problemId, code, language) => 
    api.post('/submissions', {
      userId: userId,
      problemId: problemId,
      sourceCode: code,
      languageId: language,
    }),

  // Get submission status
  getSubmissionStatus: (submissionId) => 
    api.get(`/submissions/${submissionId}`),
};

export default api;
