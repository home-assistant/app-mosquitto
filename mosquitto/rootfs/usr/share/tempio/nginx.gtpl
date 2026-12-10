# Run nginx in foreground.
daemon off;

# This is run inside Docker.
user root;

# Pid storage location.
pid /var/run/nginx.pid;

# Set number of worker processes.
worker_processes 1;

# Write error log to the add-on log.
error_log /proc/1/fd/1 error;

# Max num of simultaneous connections by a worker process.
events {
  worker_connections 64;
}

http {
  access_log              off;
  gzip                    off;
  keepalive_timeout       65;
  server_tokens           off;
  tcp_nodelay             on;
  tcp_nopush              on;

  server {
    listen 127.0.0.1:80 default_server;
    server_name _;

    keepalive_timeout 5;
    root /dev/null;

    # Logins are checked by the Supervisor: over its Unix socket where it
    # provides one, and over TCP with the token otherwise.
    location /authentication {
      {{- if env "SUPERVISOR_SOCKET" }}
      proxy_pass              http://unix:{{ env "SUPERVISOR_SOCKET" }}:/auth;
      {{- else }}
      proxy_set_header        X-Supervisor-Token "{{ env "SUPERVISOR_TOKEN" }}";
      proxy_pass              http://supervisor/auth;
      {{- end }}
    }

    location = /superuser {
      return 200;
    }

    location = /acl {
      return 200;
    }
  }
}