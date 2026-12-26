pipeline {
  agent any

  options {
    timestamps()
  }

  stages {
    stage('Backend') {
      steps {
        dir('backend') {
          sh './mvnw -B test'
        }
      }
    }
    stage('Frontend') {
      steps {
        dir('frontend') {
          sh 'npm ci'
          sh 'npm test'
          sh 'npm run build'
        }
      }
    }
    stage('Images') {
      steps {
        sh 'docker compose build'
      }
    }
  }
}
