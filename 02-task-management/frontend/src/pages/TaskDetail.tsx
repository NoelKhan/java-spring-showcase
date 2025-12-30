import { useQuery } from '@tanstack/react-query';
import { useParams } from 'react-router-dom';
import { taskAPI, commentAPI } from '../api';

export default function TaskDetail() {
  const { id } = useParams<{ id: string }>();
  
  const { data: task } = useQuery({
    queryKey: ['task', id],
    queryFn: () => taskAPI.getById(Number(id)),
  });

  const { data: comments } = useQuery({
    queryKey: ['task-comments', id],
    queryFn: () => commentAPI.getByTask(Number(id)),
  });

  if (!task) return <div>Loading...</div>;

  return (
    <div>
      <h1 className="text-3xl font-bold mb-4">{task.data.title}</h1>
      
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div className="md:col-span-2">
          <div className="bg-white p-6 rounded-lg shadow mb-6">
            <h2 className="text-xl font-semibold mb-4">Description</h2>
            <p className="text-gray-700">{task.data.description}</p>
          </div>

          <div className="bg-white p-6 rounded-lg shadow">
            <h2 className="text-xl font-semibold mb-4">Comments ({task.data.commentCount})</h2>
            <div className="space-y-4">
              {comments?.data?.map((comment) => (
                <div key={comment.id} className="border-l-4 border-blue-500 pl-4">
                  <div className="font-medium">{comment.author.fullName}</div>
                  <p className="text-gray-700 mt-1">{comment.content}</p>
                  <div className="text-xs text-gray-500 mt-1">
                    {new Date(comment.createdAt).toLocaleString()}
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>

        <div>
          <div className="bg-white p-6 rounded-lg shadow">
            <h2 className="text-xl font-semibold mb-4">Details</h2>
            <dl className="space-y-2">
              <div>
                <dt className="text-sm font-medium text-gray-500">Status</dt>
                <dd className="mt-1">{task.data.status}</dd>
              </div>
              <div>
                <dt className="text-sm font-medium text-gray-500">Priority</dt>
                <dd className="mt-1">{task.data.priority}</dd>
              </div>
              <div>
                <dt className="text-sm font-medium text-gray-500">Assignee</dt>
                <dd className="mt-1">{task.data.assignee?.fullName || 'Unassigned'}</dd>
              </div>
              <div>
                <dt className="text-sm font-medium text-gray-500">Reporter</dt>
                <dd className="mt-1">{task.data.reporter.fullName}</dd>
              </div>
            </dl>
          </div>
        </div>
      </div>
    </div>
  );
}
