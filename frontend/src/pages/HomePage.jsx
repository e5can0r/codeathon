import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { contestAPI } from '../services/api';

function HomePage() {
  const [contests, setContests] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [joiningContest, setJoiningContest] = useState(null);
  const [usernameInput, setUsernameInput] = useState('');
  const [showUsernameModal, setShowUsernameModal] = useState(false);
  const [selectedContestId, setSelectedContestId] = useState(null);
  const navigate = useNavigate();

  useEffect(() => {
    fetchContests();
  }, []);

  const fetchContests = async () => {
    try {
      const response = await contestAPI.getAllContests();
      setContests(response.data);
      setError('');
    } catch (err) {
      setError('Failed to load contests');
      console.error('Contests error:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleJoinClick = (contestId) => {
    setSelectedContestId(contestId);
    setShowUsernameModal(true);
    setUsernameInput('');
  };

  const handleJoinContest = async (e) => {
    e.preventDefault();
    if (!usernameInput.trim()) return;

    setJoiningContest(selectedContestId);
    try {
      const response = await contestAPI.joinContest(selectedContestId, usernameInput);
      const { user_id } = response.data;
      
      // Store user info in localStorage
      localStorage.setItem('userId', user_id);
      localStorage.setItem('username', usernameInput);
      localStorage.setItem('contestId', selectedContestId);

      // Navigate to contest page
      navigate(`/contest/${selectedContestId}`);
    } catch (err) {
      alert(err.response?.data?.error || 'Failed to join contest. Please try again.');
    } finally {
      setJoiningContest(null);
      setShowUsernameModal(false);
    }
  };

  const getContestStatus = (contest) => {
    const now = new Date();
    const startTime = new Date(contest.startTime);
    const endTime = new Date(contest.endTime);

    if (now < startTime) {
      return { status: 'upcoming', label: 'Upcoming', color: 'bg-blue-100 text-blue-800' };
    } else if (now >= startTime && now <= endTime) {
      return { status: 'live', label: 'Live Now', color: 'bg-green-100 text-green-800' };
    } else {
      return { status: 'ended', label: 'Ended', color: 'bg-gray-100 text-gray-800' };
    }
  };

  const formatDate = (dateString) => {
    const date = new Date(dateString);
    return date.toLocaleString('en-US', {
      month: 'short',
      day: 'numeric',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  };

  const getTimeUntilStart = (contest) => {
    const now = new Date();
    const start = new Date(contest.startTime);
    const diff = start - now;

    if (diff <= 0) return null;

    const days = Math.floor(diff / (1000 * 60 * 60 * 24));
    const hours = Math.floor((diff % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60));
    const minutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60));

    if (days > 0) return `Starts in ${days}d ${hours}h`;
    if (hours > 0) return `Starts in ${hours}h ${minutes}m`;
    return `Starts in ${minutes}m`;
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-blue-600 to-purple-700 flex items-center justify-center">
        <div className="text-center">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-white mx-auto mb-4"></div>
          <p className="text-white text-lg">Loading contests...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-600 to-purple-700">
      {/* Header */}
      <header className="bg-white/10 backdrop-blur-md border-b border-white/20">
        <div className="max-w-6xl mx-auto px-4 py-6">
          <div className="text-center">
            <h1 className="text-4xl font-bold text-white mb-2">Codeathon</h1>
            <p className="text-white/90 text-lg">Real-Time Coding Contests</p>
          </div>
        </div>
      </header>

      {/* Main Content */}
      <div className="max-w-6xl mx-auto px-4 py-8">
        {error && (
          <div className="bg-red-500 text-white px-6 py-4 rounded-lg mb-6">
            {error}
          </div>
        )}

        {contests.length === 0 ? (
          <div className="bg-white rounded-lg shadow-2xl p-12 text-center">
            <div className="text-6xl mb-4">📅</div>
            <h2 className="text-2xl font-bold text-gray-800 mb-2">No Contests Available</h2>
            <p className="text-gray-600">Check back soon for upcoming contests!</p>
          </div>
        ) : (
          <div className="space-y-6">
            {contests.map((contest) => {
              const contestStatus = getContestStatus(contest);
              const timeUntil = getTimeUntilStart(contest);
              const canJoin = contestStatus.status === 'live' || contestStatus.status === 'upcoming';

              return (
                <div
                  key={contest.id}
                  className="bg-white rounded-lg shadow-2xl overflow-hidden transform transition hover:scale-102 hover:shadow-3xl"
                >
                  <div className="p-6">
                    <div className="flex flex-col md:flex-row md:items-start md:justify-between mb-4">
                      <div className="flex-1">
                        <div className="flex items-center space-x-3 mb-2">
                          <h2 className="text-2xl font-bold text-gray-800">{contest.title}</h2>
                          <span className={`px-3 py-1 rounded-full text-sm font-semibold ${contestStatus.color}`}>
                            {contestStatus.label}
                          </span>
                        </div>
                        {contest.description && (
                          <p className="text-gray-600 mb-4">{contest.description}</p>
                        )}
                      </div>
                      {canJoin && (
                        <button
                          onClick={() => handleJoinClick(contest.id)}
                          className="mt-4 md:mt-0 md:ml-4 bg-blue-600 hover:bg-blue-700 text-white font-semibold px-6 py-3 rounded-lg transition duration-200 whitespace-nowrap"
                        >
                          Join Contest
                        </button>
                      )}
                    </div>

                    <div className="grid grid-cols-1 md:grid-cols-3 gap-4 text-sm">
                      <div className="flex items-center space-x-2">
                        <span className="text-2xl">🕐</span>
                        <div>
                          <div className="font-semibold text-gray-700">Start Time</div>
                          <div className="text-gray-600">{formatDate(contest.startTime)}</div>
                        </div>
                      </div>
                      <div className="flex items-center space-x-2">
                        <span className="text-2xl">🏁</span>
                        <div>
                          <div className="font-semibold text-gray-700">End Time</div>
                          <div className="text-gray-600">{formatDate(contest.endTime)}</div>
                        </div>
                      </div>
                      <div className="flex items-center space-x-2">
                        <span className="text-2xl">📝</span>
                        <div>
                          <div className="font-semibold text-gray-700">Problems</div>
                          <div className="text-gray-600">{contest.problems?.length || 0} problems</div>
                        </div>
                      </div>
                    </div>

                    {timeUntil && contestStatus.status === 'upcoming' && (
                      <div className="mt-4 bg-blue-50 border border-blue-200 rounded-lg px-4 py-3 text-blue-800 font-semibold">
                        ⏰ {timeUntil}
                      </div>
                    )}
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </div>

      {/* Username Modal */}
      {showUsernameModal && (
        <div className="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center p-4 z-50">
          <div className="bg-white rounded-lg shadow-2xl p-8 w-full max-w-md">
            <h2 className="text-2xl font-bold text-gray-800 mb-4">Join Contest</h2>
            <form onSubmit={handleJoinContest}>
              <div className="mb-6">
                <label htmlFor="username" className="block text-sm font-medium text-gray-700 mb-2">
                  Enter Your Username
                </label>
                <input
                  type="text"
                  id="username"
                  value={usernameInput}
                  onChange={(e) => setUsernameInput(e.target.value)}
                  className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition"
                  placeholder="Your username"
                  required
                  autoFocus
                />
              </div>

              <div className="flex space-x-3">
                <button
                  type="button"
                  onClick={() => setShowUsernameModal(false)}
                  className="flex-1 bg-gray-200 hover:bg-gray-300 text-gray-800 font-semibold py-3 px-4 rounded-lg transition duration-200"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={joiningContest !== null}
                  className="flex-1 bg-blue-600 hover:bg-blue-700 text-white font-semibold py-3 px-4 rounded-lg transition duration-200 disabled:bg-gray-400 disabled:cursor-not-allowed"
                >
                  {joiningContest ? 'Joining...' : 'Join'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

export default HomePage;
