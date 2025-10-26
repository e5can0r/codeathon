import React from 'react';

function ProblemView({ problem }) {
  if (!problem) {
    return (
      <div className="bg-white rounded-lg shadow-lg p-6">
        <div className="flex justify-center items-center py-8">
          <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
        </div>
      </div>
    );
  }

  return (
    <div className="bg-white rounded-lg shadow-lg p-6 overflow-y-auto">
      <div className="mb-4">
        <h2 className="text-3xl font-bold text-gray-800 mb-2">{problem.title}</h2>
        <div className="flex items-center space-x-4 text-sm">
          <span className="px-3 py-1 bg-blue-100 text-blue-800 rounded-full font-semibold">
            {problem.difficulty || 'Medium'}
          </span>
          <span className="text-gray-600">
            Max Score: <span className="font-semibold text-blue-600">{problem.max_score || 100}</span>
          </span>
        </div>
      </div>

      <div className="prose max-w-none">
        <div className="mb-6">
          <h3 className="text-xl font-semibold text-gray-800 mb-2">Description</h3>
          <p className="text-gray-700 leading-relaxed whitespace-pre-wrap">
            {problem.description || 'No description available'}
          </p>
        </div>

        {problem.input_format && (
          <div className="mb-6">
            <h3 className="text-xl font-semibold text-gray-800 mb-2">Input Format</h3>
            <p className="text-gray-700 leading-relaxed whitespace-pre-wrap">
              {problem.input_format}
            </p>
          </div>
        )}

        {problem.output_format && (
          <div className="mb-6">
            <h3 className="text-xl font-semibold text-gray-800 mb-2">Output Format</h3>
            <p className="text-gray-700 leading-relaxed whitespace-pre-wrap">
              {problem.output_format}
            </p>
          </div>
        )}

        {problem.constraints && (
          <div className="mb-6">
            <h3 className="text-xl font-semibold text-gray-800 mb-2">Constraints</h3>
            <p className="text-gray-700 leading-relaxed whitespace-pre-wrap">
              {problem.constraints}
            </p>
          </div>
        )}

        {problem.examples && problem.examples.length > 0 && (
          <div className="mb-6">
            <h3 className="text-xl font-semibold text-gray-800 mb-2">Examples</h3>
            <div className="space-y-4">
              {problem.examples.map((example, index) => (
                <div key={index} className="bg-gray-50 rounded-lg p-4">
                  <div className="mb-2">
                    <span className="font-semibold text-gray-700">Input:</span>
                    <pre className="mt-1 bg-white p-3 rounded border border-gray-200 overflow-x-auto">
                      <code>{example.input}</code>
                    </pre>
                  </div>
                  <div>
                    <span className="font-semibold text-gray-700">Output:</span>
                    <pre className="mt-1 bg-white p-3 rounded border border-gray-200 overflow-x-auto">
                      <code>{example.output}</code>
                    </pre>
                  </div>
                  {example.explanation && (
                    <div className="mt-2">
                      <span className="font-semibold text-gray-700">Explanation:</span>
                      <p className="mt-1 text-gray-600">{example.explanation}</p>
                    </div>
                  )}
                </div>
              ))}
            </div>
          </div>
        )}
      </div>
    </div>
  );
}

export default ProblemView;
