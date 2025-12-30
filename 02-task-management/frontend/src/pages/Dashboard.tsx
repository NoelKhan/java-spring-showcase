import { useQuery } from '@tanstack/react-query';
import { projectAPI, taskAPI } from '../api';
import { Link } from 'react-router-dom';

export default function Dashboard() {
  const { data: projects } = useQuery({
    queryKey: ['my-projects'],
    queryFn: () => projectAPI.getMyProjects(),
  });

  const { data: tasks } = useQuery({
    queryKey: ['my-tasks'],
    queryFn: () => taskAPI.getMyTasks(),
  });

  return (
    <div>
      <h1 className="text-3xl font-bold mb-6">Dashboard</h1>
      
      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        <div className="bg-white p-6 rounded-lg shadow">
          <div className="flex justify-between items-center mb-4">
            <h2 className="text-xl font-semibold">My Projects</h2>
            <Link to="/projects" className="text-blue-500 hover:text-blue-700">View All</Link>
          </div>
          <div className="space-y-2">
            {projects?.data?.slice(0, 5).map((project) => (
              <Link
                key={project.id}
                to={`/projects/${project.id}`}
                className="block p-3 hover:bg-gray-50 rounded"
              >
                <div className="font-medium">{project.name}</div>
                <div className="text-sm text-gray-500">
                  {project.completedTaskCount} / {project.taskCount} tasks completed
                </div>
              </Link>
            ))}
          </div>
        </div>

        <div className="bg-white p-6 rounded-lg shadow">
          <div className="flex justify-between items-center mb-4">
            <h2 className="text-xl font-semibold">My Tasks</h2>
            <Link to="/tasks" className="text-blue-500 hover:text-blue-700">View All</Link>
          </div>
          <div className="space-y-2">
            {tasks?.data?.slice(0, 5).map((task) => (
              <Link
                key={task.id}
                to={`/tasks/${task.id}`}
                className="block p-3 hover:bg-gray-50 rounded"
              >
                <div className="font-medium">{task.title}</div>
                <div className="flex gap-2 text-sm mt-1">
                  <span className={`px-2 py-1 rounded text-xs ${
                    task.priority === 'URGENT' ? 'bg-red-100 text-red-800' :
                    task.priority === 'HIGH' ? 'bg-orange-100 text-orange-800' :
                    'bg-blue-100 text-blue-800'
                  }`}>{task.priority}</span>
                  <span className="px-2 py-1 rounded text-xs bg-gray-100">{task.status}</span>
                </div>
              </Link>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
