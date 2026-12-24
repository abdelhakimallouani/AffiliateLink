pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        skipDefaultCheckout(true)
    }

    environment {
        AFFILIATE_IP_HASH_SECRET = credentials('affiliate-ip-hash-secret')

        // Valeurs factices, réservées aux tests
        ADMIN_EMAIL    = 'admin@test.local'
        ADMIN_PASSWORD = 'TestAdmin123!'
        JWT_SECRET     = 'dGVzdC1vbmx5LWp3dC1zZWNyZXQta2V5LTMyLWJ5dGVzIQ=='
    }

    stages {

        // 1. Checkout
        stage('Checkout') {
            steps {
                echo 'Checking out AffiliateLink from GitHub...'
                checkout scm
            }
        }

        // 2. Environment Information
        stage('Environment Info') {
            steps {
                script {
                    if (isUnix()) {
                        sh '''
                            echo "========== JAVA =========="
                            java -version

                            echo "========== MAVEN =========="
                            mvn -version

                            echo "========== DOCKER =========="
                            docker --version || true
                            docker ps || true

                            echo "========== GIT =========="
                            git rev-parse --short HEAD
                        '''
                    } else {
                        bat '''
                            @echo off

                            echo ========== JAVA ==========
                            java -version

                            echo ========== MAVEN ==========
                            call mvn -version

                            echo ========== DOCKER ==========
                            docker --version

                            echo ========== GIT ==========
                            git rev-parse --short HEAD
                        '''
                    }
                }
            }
        }

        // 3. Docker Diagnostic
        stage('Docker Diagnostic') {
            steps {
                script {
                    if (isUnix()) {
                        sh '''
                            echo "========== USER =========="
                            whoami

                            echo "========== DOCKER PATH =========="
                            command -v docker || true

                            echo "========== DOCKER VERSION =========="
                            docker version || true

                            echo "========== DOCKER CONTAINERS =========="
                            docker ps || true

                            echo "========== DOCKER HOST =========="
                            printenv DOCKER_HOST || true
                        '''
                    } else {
                        bat '''
                            @echo off

                            echo ========== WINDOWS USER ==========
                            whoami

                            echo ========== DOCKER EXECUTABLE ==========
                            where.exe docker

                            echo ========== DOCKER VERSION ==========
                            docker version

                            echo ========== DOCKER CONTAINERS ==========
                            docker ps

                            echo ========== DOCKER HOST ==========
                            echo %DOCKER_HOST%
                        '''
                    }
                }
            }
        }

        // 4. Clean and Build
        stage('Build') {
            steps {
                echo 'Cleaning and compiling AffiliateLink...'

                script {
                    if (isUnix()) {
                        sh 'mvn -B clean compile'
                    } else {
                        bat 'mvn -B clean compile'
                    }
                }
            }
        }

        // 5. Run Tests
        stage('Test') {
            steps {
                echo 'Running all AffiliateLink tests...'

                script {
                    if (isUnix()) {
                        sh 'mvn -B -e -DtrimStackTrace=false test'
                    } else {
                        bat 'mvn -B -e -DtrimStackTrace=false test'
                    }
                }
            }

            post {
                always {
                    junit(
                        allowEmptyResults: true,
                        testResults: '**/target/surefire-reports/TEST-*.xml'
                    )

                    archiveArtifacts(
                        artifacts: '**/target/surefire-reports/*',
                        allowEmptyArchive: true
                    )
                }
            }
        }

        // 6. Package Application
        stage('Package') {
            steps {
                echo 'Packaging AffiliateLink WAR...'

                script {
                    if (isUnix()) {
                        sh 'mvn -B package -DskipTests'
                    } else {
                        bat 'mvn -B package -DskipTests'
                    }
                }
            }
        }

        // 7. Docker Build and Push
        stage('Docker Push') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'dockerhub-credentials',
                    usernameVariable: 'DOCKERHUB_USER',
                    passwordVariable: 'DOCKERHUB_TOKEN'
                )]) {
                    bat '''
                        @echo off
                        echo %DOCKERHUB_TOKEN%| docker login -u %DOCKERHUB_USER% --password-stdin || exit /b 1
                        docker build -t %DOCKERHUB_USER%/affiliatelink:%BUILD_NUMBER% -t %DOCKERHUB_USER%/affiliatelink:latest . || exit /b 1
                        docker push %DOCKERHUB_USER%/affiliatelink:%BUILD_NUMBER% || exit /b 1
                        docker push %DOCKERHUB_USER%/affiliatelink:latest || exit /b 1
                        docker logout
                    '''
                }
            }
        }
    }

    post {
        always {
            archiveArtifacts(
                artifacts: 'target/*.war,target/site/jacoco/**',
                allowEmptyArchive: true
            )
        }

        success {
            echo 'AffiliateLink CI: SUCCESS'
        }

        failure {
            echo 'AffiliateLink CI: FAILED'
            echo 'Check Docker Diagnostic and Surefire reports.'
        }
    }
}