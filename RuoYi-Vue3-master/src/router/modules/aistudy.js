import Layout from '@/layout'

const aistudyRouter = {
  path: '/aistudy',
  component: Layout,
  redirect: '/aistudy/dashboard',
  name: 'AiStudy',
  meta: {
    title: 'AI学习计划',
    icon: 'education'
  },
  children: [
    {
      path: 'dashboard',
      component: () => import('@/views/aistudy/dashboard/index'),
      name: 'AiStudyDashboard',
      meta: { 
        title: '功能总览', 
        icon: 'dashboard',
        affix: true
      }
    },
    {
      path: 'profile',
      component: () => import('@/views/aistudy/profile/index'),
      name: 'UserProfile',
      meta: { 
        title: '用户档案', 
        icon: 'user'
      }
    },
    {
      path: 'plan/generate',
      component: () => import('@/views/aistudy/plan/generate'),
      name: 'GeneratePlan',
      meta: { 
        title: 'AI计划生成', 
        icon: 'guide'
      }
    },
    {
      path: 'email',
      component: () => import('@/views/aistudy/email/index'),
      name: 'EmailTest',
      meta: { 
        title: '邮件推送', 
        icon: 'message'
      }
    }
  ]
}

export default aistudyRouter