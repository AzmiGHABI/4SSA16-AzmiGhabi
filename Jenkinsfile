pipeline {
    agent any

    stages {
        stage('Checkout') {
            steps {
                checkout scm
                echo "Commit: ${env.GIT_COMMIT}"
            }
        }

        stage('Build & Test Maven') {
            steps {
                dir('backend') {
                    sh 'chmod +x mvnw'
                    sh './mvnw -B -ntp clean package -DskipTests'
                }
            }
            post {
                success {
                    archiveArtifacts artifacts: 'backend/target/*.jar', allowEmptyArchive: true
                }
            }
        }

        stage('SonarQube Analysis') {
            steps {
                withCredentials([string(credentialsId: 'sonar-token', variable: 'SONAR_TOKEN')]) {
                    dir('backend') {
                        sh "./mvnw -B -ntp org.sonarsource.scanner.maven:sonar-maven-plugin:5.9.0.7382:sonar -Dsonar.host.url=http://localhost:9000 -Dsonar.token=${SONAR_TOKEN} -Dsonar.projectKey=azmighabi-backend -Dsonar.projectName=4SSA16-AzmiGHABI-backend"
                    }
                }
            }
        }

        stage('Docker Build') {
            steps {
                sh 'docker build -t backend-app:latest -t azmighabi_4ssa16_appgestiondesprojets:${BUILD_NUMBER} -t azmighabi_4ssa16_appgestiondesprojets:latest ./backend'
                sh 'docker image ls backend-app'
                sh 'docker image ls azmighabi_4ssa16_appgestiondesprojets'
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub', usernameVariable: 'DOCKER_USER', passwordVariable: 'DOCKER_PASS')]) {
                    sh 'echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin'
                    sh 'docker tag backend-app:latest "$DOCKER_USER/backend-app:latest"'
                    sh 'docker push "$DOCKER_USER/backend-app:latest"'
                }
            }
        }

        stage('Deploy MySQL') {
            steps {
                sh '''
                    docker network create devops-net >/dev/null 2>&1 || true
                    docker rm -f mysql >/dev/null 2>&1 || true
                    docker run -d --name mysql --network devops-net \
                        -e MYSQL_ROOT_PASSWORD=root \
                        -e MYSQL_DATABASE=test_db \
                        -v mysql_data:/var/lib/mysql \
                        mysql:8.0
                    for i in $(seq 1 30); do
                        if docker exec mysql mysqladmin ping -h localhost -proot --silent >/dev/null 2>&1; then
                            echo "MySQL pret"
                            exit 0
                        fi
                        sleep 3
                    done
                    echo "MySQL non disponible"
                    docker logs --tail 30 mysql
                    exit 1
                '''
            }
        }

        stage('Deploy backend-app') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub', usernameVariable: 'DOCKER_USER', passwordVariable: 'DOCKER_PASS')]) {
                    sh 'echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin'
                    sh '''
                        docker rm -f backend-app >/dev/null 2>&1 || true
                        docker pull "$DOCKER_USER/backend-app:latest"
                        docker run -d --name backend-app --network devops-net \
                            -p 8081:8080 \
                            -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/test_db?createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true&useSSL=false" \
                            -e SPRING_DATASOURCE_USERNAME=root \
                            -e SPRING_DATASOURCE_PASSWORD=root \
                            "$DOCKER_USER/backend-app:latest"
                    '''
                }
            }
        }

        stage('Verify') {
            steps {
                sh '''
                    docker ps --filter name=mysql --filter name=backend-app --format "table {{.Names}}\t{{.Image}}\t{{.Status}}\t{{.Ports}}"
                    for i in $(seq 1 30); do
                        if curl -sf http://localhost:8081/actuator/health >/dev/null; then
                            echo "Application deployee et saine"
                            break
                        fi
                        sleep 3
                    done
                    docker logs --tail 40 backend-app
                '''
            }
        }
    }
}