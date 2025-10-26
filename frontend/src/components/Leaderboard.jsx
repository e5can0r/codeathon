import React, { useState, useEffect } from 'react';
import { contestAPI } from '../services/api';

function Leaderboard({ contestId }) {
  const [leaderboard, setLeaderboard] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const currentUsername = localStorage.getItem('username');

  const fetchLeaderboard = async () => {
    try {
      const response = await contestAPI.getLeaderboard(contestId);
      setLeaderboard(response.data);
      setError('');
    } catch (err) {
      setError('Failed to load leaderboard');
      console.error('Leaderboard error:', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchLeaderboard();

    // Poll every 20 seconds
    const interval = setInterval(fetchLeaderboard, 20000);

    return () => clearInterval(interval);
  }, [contestId]);

  if (loading) {
    return (
      <div className="bg-white rounded-lg shadow-lg p-6">
        <h2 className="text-2xl font-bold text-gray-800 mb-4">Leaderboard</h2>
        <div className="flex justify-center items-center py-8">
          <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="bg-white rounded-lg shadow-lg p-6">
        <h2 className="text-2xl font-bold text-gray-800 mb-4">Leaderboard</h2>
        <div className="text-red-600 text-center py-4">{error}</div>
      </div>
    );
  }

  return (
    <div className="bg-white rounded-lg shadow-lg p-6">
      <div className="flex items-center justify-between mb-4">
        <h2 className="text-2xl font-bold text-gray-800">Leaderboard</h2>
        <span className="text-sm text-gray-500">Updates every 20s</span>
      </div>

      <div className="space-y-2">
        {leaderboard.length === 0 ? (
          <div className="text-center text-gray-500 py-8">
            No participants yet
          </div>
        ) : (
          leaderboard.map((entry, index) => {
            const isCurrentUser = entry.username === currentUsername;
            const rankColors = {
              0: 'bg-yellow-100 border-yellow-400',
              1: 'bg-gray-100 border-gray-400',
              2: 'bg-orange-100 border-orange-400',
            };
            const rankColor = rankColors[index] || 'bg-white border-gray-200';

            return (
              <div
                key={entry.user_id}
                className={`flex items-center justify-between p-4 rounded-lg border-2 ${rankColor} ${
                  isCurrentUser ? 'ring-2 ring-blue-500' : ''
                } transition`}
              >
                <div className="flex items-center space-x-4">
                  <div className="text-lg font-bold text-gray-700 w-8">
                    #{entry.rank}
                  </div>
                  <div>
                    <div className="font-semibold text-gray-800">
                      {entry.username}
                      {isCurrentUser && (
                        <span className="ml-2 text-xs bg-blue-600 text-white px-2 py-1 rounded">
                          You
                        </span>
                      )}
                    </div>
                  </div>
                </div>
                <div className="text-right">
                  <div className="text-2xl font-bold text-blue-600">
                    {entry.total_score}
                  </div>
                  <div className="text-xs text-gray-500">points</div>
                </div>
              </div>
            );
          })
        )}
      </div>
    </div>
  );
}

export default Leaderboard;
