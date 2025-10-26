import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { contestAPI } from '../services/api';
import ProblemView from '../components/ProblemView';
import CodeEditor from '../components/CodeEditor';
import Leaderboard from '../components/Leaderboard';

function ContestPage() {
  const { contestId } = useParams();
  const navigate = useNavigate();
  const [contest, setContest] = useState(null);
  const [selectedProblem, setSelectedProblem] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const username = localStorage.getItem('username');

  useEffect(() => {
    // Check if user has joined
    const userId = localStorage.getItem('userId');
    const storedContestId = localStorage.getItem('contestId');
    
    if (!userId || !username || storedContestId !== contestId) {
      navigate('/');
      return;
    }

    fetchContest();
  }, [contestId, navigate, username]);

  const fetchContest = async () => {
    try {
      const response = await contestAPI.getContest(contestId);
      setContest(response.data);
      
      // Select first problem by default
      if (response.data.problems && response.data.problems.length > 0) {
        setSelectedProblem(response.data.problems[0]);
      }
      
      setError('');
    } catch (err) {
      setError('Failed to load contest details');
      console.error('Contest error:', err);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gray-100 flex items-center justify-center">
        <div className="text-center">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto mb-4"></div>
          <p className="text-gray-600">Loading contest...</p>
        </div>
      </div>
    );
  }

  if (error || !contest) {
    return (
      <div className="min-h-screen bg-gray-100 flex items-center justify-center">
        <div className="bg-white rounded-lg shadow-lg p-8 max-w-md">
          <h2 className="text-2xl font-bold text-red-600 mb-4">Error</h2>
          <p className="text-gray-700 mb-4">{error || 'Contest not found'}</p>
          <button
            onClick={() => navigate('/')}
            className="bg-blue-600 hover:bg-blue-700 text-white font-semibold px-6 py-2 rounded-lg transition duration-200"
          >
            Back to Home
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-100">
      {/* Header */}
      <header className="bg-white shadow-md">
        <div className="max-w-7xl mx-auto px-4 py-4">
          <div className="flex items-center justify-between">
            <div>
              <h1 className="text-2xl font-bold text-gray-800">{contest.title}</h1>
              <p className="text-sm text-gray-600">Participant: {username}</p>
            </div>
            <button
              onClick={() => {
                localStorage.clear();
                navigate('/');
              }}
              className="text-red-600 hover:text-red-700 font-semibold"
            >
              Leave Contest
            </button>
          </div>
        </div>
      </header>

      {/* Problem Tabs */}
      {contest.problems && contest.problems.length > 1 && (
        <div className="bg-white border-b">
          <div className="max-w-7xl mx-auto px-4">
            <div className="flex space-x-2 overflow-x-auto">
              {contest.problems.map((problem) => (
                <button
                  key={problem.id}
                  onClick={() => setSelectedProblem(problem)}
                  className={`px-4 py-3 font-semibold transition whitespace-nowrap ${
                    selectedProblem?.id === problem.id
                      ? 'text-blue-600 border-b-2 border-blue-600'
                      : 'text-gray-600 hover:text-gray-800'
                  }`}
                >
                  {problem.title}
                </button>
              ))}
            </div>
          </div>
        </div>
      )}

      {/* Main Content */}
      <div className="max-w-7xl mx-auto px-4 py-6">
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6" style={{ height: 'calc(100vh - 200px)' }}>
          {/* Left: Problem View */}
          <div className="lg:col-span-1 overflow-hidden">
            <ProblemView problem={selectedProblem} />
          </div>

          {/* Middle: Code Editor */}
          <div className="lg:col-span-1 overflow-hidden">
            {selectedProblem && (
              <CodeEditor contestId={contestId} problemId={selectedProblem.id} />
            )}
          </div>

          {/* Right: Leaderboard */}
          <div className="lg:col-span-1 overflow-hidden">
            <Leaderboard contestId={contestId} />
          </div>
        </div>
      </div>
    </div>
  );
}

export default ContestPage;
