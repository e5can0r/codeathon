import React, { useState, useEffect } from 'react';
import Editor from '@monaco-editor/react';
import { contestAPI } from '../services/api';

function CodeEditor({ contestId, problemId }) {
  const [code, setCode] = useState('// Write your code here\n');
  const [language, setLanguage] = useState('python');
  const [submitting, setSubmitting] = useState(false);
  const [submissionStatus, setSubmissionStatus] = useState(null);
  const [polling, setPolling] = useState(false);

  const languageOptions = [
    { value: 'python', label: 'Python', monaco: 'python' },
    { value: 'javascript', label: 'JavaScript', monaco: 'javascript' },
    { value: 'java', label: 'Java', monaco: 'java' },
    { value: 'cpp', label: 'C++', monaco: 'cpp' },
    { value: 'go', label: 'Go', monaco: 'go' },
  ];

  const pollSubmission = async (submissionId) => {
    setPolling(true);
    const maxAttempts = 60; // Poll for up to 3 minutes
    let attempts = 0;

    const poll = async () => {
      try {
        const response = await contestAPI.getSubmissionStatus(submissionId);
        const status = response.data.status;
        setSubmissionStatus(response.data);

        // Stop polling if status is final
        if (status === 'ACCEPTED' || status === 'WRONG_ANSWER' || 
            status === 'RUNTIME_ERROR' || status === 'TIME_LIMIT_EXCEEDED' ||
            status === 'COMPILATION_ERROR' || status === 'Accepted' || 
            status === 'Wrong Answer' || status === 'Runtime Error' || 
            status === 'Time Limit Exceeded' || status === 'Compilation Error') {
          setPolling(false);
          return true;
        }

        // Continue polling
        attempts++;
        if (attempts < maxAttempts) {
          setTimeout(() => poll(), 2500); // Poll every 2.5 seconds
        } else {
          setPolling(false);
          setSubmissionStatus({ ...response.data, status: 'Timeout' });
        }
      } catch (err) {
        console.error('Polling error:', err);
        setPolling(false);
      }
    };

    poll();
  };

  const handleSubmit = async () => {
    if (!code.trim()) {
      alert('Please write some code before submitting');
      return;
    }

    // Get userId from localStorage
    const userId = localStorage.getItem('userId');
    if (!userId) {
      alert('User not found. Please rejoin the contest.');
      return;
    }

    setSubmitting(true);
    setSubmissionStatus(null);

    try {
      const response = await contestAPI.submitCode(parseInt(userId), problemId, code, language);
      const { submissionId } = response.data;
      
      // Start polling for submission status
      setSubmissionStatus({ status: 'Queued', submissionId });
      pollSubmission(submissionId);
    } catch (err) {
      alert(err.response?.data?.error || 'Failed to submit code');
    } finally {
      setSubmitting(false);
    }
  };

  const getStatusColor = (status) => {
    const colors = {
      'Queued': 'bg-gray-100 text-gray-800',
      'Running': 'bg-blue-100 text-blue-800',
      'Accepted': 'bg-green-100 text-green-800',
      'Wrong Answer': 'bg-red-100 text-red-800',
      'Runtime Error': 'bg-orange-100 text-orange-800',
      'Time Limit Exceeded': 'bg-yellow-100 text-yellow-800',
      'Compilation Error': 'bg-purple-100 text-purple-800',
      'Timeout': 'bg-gray-100 text-gray-800',
    };
    return colors[status] || 'bg-gray-100 text-gray-800';
  };

  return (
    <div className="bg-white rounded-lg shadow-lg p-6 h-full flex flex-col">
      <div className="flex items-center justify-between mb-4">
        <h2 className="text-2xl font-bold text-gray-800">Code Editor</h2>
        <div className="flex items-center space-x-4">
          <select
            value={language}
            onChange={(e) => setLanguage(e.target.value)}
            className="px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none"
          >
            {languageOptions.map((lang) => (
              <option key={lang.value} value={lang.value}>
                {lang.label}
              </option>
            ))}
          </select>
          <button
            onClick={handleSubmit}
            disabled={submitting || polling}
            className="bg-blue-600 hover:bg-blue-700 text-white font-semibold px-6 py-2 rounded-lg transition duration-200 disabled:bg-gray-400 disabled:cursor-not-allowed"
          >
            {submitting ? 'Submitting...' : 'Submit Code'}
          </button>
        </div>
      </div>

      <div className="flex-1 border border-gray-300 rounded-lg overflow-hidden mb-4">
        <Editor
          height="100%"
          language={languageOptions.find(l => l.value === language)?.monaco || 'python'}
          value={code}
          onChange={(value) => setCode(value || '')}
          theme="vs-dark"
          options={{
            minimap: { enabled: false },
            fontSize: 14,
            lineNumbers: 'on',
            scrollBeyondLastLine: false,
            automaticLayout: true,
          }}
        />
      </div>

      {submissionStatus && (
        <div className="bg-gray-50 rounded-lg p-4 space-y-2">
          <div className="flex items-center justify-between">
            <span className="font-semibold text-gray-700">Submission Status:</span>
            <span className={`px-3 py-1 rounded-full text-sm font-semibold ${getStatusColor(submissionStatus.status)}`}>
              {submissionStatus.status}
              {polling && submissionStatus.status === 'Running' && (
                <span className="ml-2 inline-block animate-spin">⏳</span>
              )}
            </span>
          </div>

          {submissionStatus.score !== undefined && (
            <div className="flex items-center justify-between">
              <span className="text-gray-600">Score:</span>
              <span className="font-bold text-blue-600">{submissionStatus.score}</span>
            </div>
          )}

          {submissionStatus.test_cases_passed !== undefined && (
            <div className="flex items-center justify-between">
              <span className="text-gray-600">Test Cases:</span>
              <span className="font-semibold">
                {submissionStatus.test_cases_passed} / {submissionStatus.total_test_cases} passed
              </span>
            </div>
          )}

          {submissionStatus.execution_time && (
            <div className="flex items-center justify-between">
              <span className="text-gray-600">Execution Time:</span>
              <span className="text-sm">{submissionStatus.execution_time}</span>
            </div>
          )}

          {polling && (
            <div className="text-center text-sm text-gray-500 pt-2">
              Checking status...
            </div>
          )}
        </div>
      )}
    </div>
  );
}

export default CodeEditor;
