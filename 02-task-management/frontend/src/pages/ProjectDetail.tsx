import { useQuery } from '@tanstack/react-query';
import { useParams } from 'react-router-dom';
import { projectAPI, taskAPI } from '../api';

export default function ProjectDetail() {
  const { id } = useParams<{ id: string }>();
  
  const { data: project } = useQuery({
    queryKey: ['project', id],
    queryFn: () => projectAPI.getById(Number(id)),
  });

  const { data: tasks } = useQuery({
    queryKey: ['project-tasks', id],
    queryFn: () => taskAPI.getByProject(Number(id)),
  });

  if (!project) return <div>Loading...</div>;

  return (
    <div>
      <h1 className="text-3xl font-bold mb-2">{project.data.name}</h1>
      <p className="text-gray-600 mb-6">{project.data.description}</p>

      <div className="bg-white p-6 rounded-lg shadow mb-6">
        <h2 className="text-xl font-semibold mb-4">Project Tasks</h2>
        <div className="space-y-2">
          {tasks?.data?.map((task) => (
            <div key={task.id} className="p-4 border rounded hover:bg-gray-50">
              <div className="font-medium">{task.title}</div>
              <div className="flex gap-2 mt-2">
                <span className={`px-2 py-1 text-xs rounded ${
                  task.priority === 'URGENT' ? 'bg-red-100 text-red-800' : 'bg-blue-100 text-blue-800'
                }`}>{task.priority}</span>
                <span className="px-2 py-1 text-xs rounded bg-gray-100">{task.status}</span>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
