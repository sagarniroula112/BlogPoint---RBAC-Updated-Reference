import { Routes } from '@angular/router';
import { PostsView } from './posts-view/posts-view';
import { LoginComponent } from './login-component/login-component';
import { CreatePost } from './create-post/create-post';
import { UserProfile } from './user-profile/user-profile';
import { Home } from './home/home';
import { RegisterComponent } from './register-component/register-component';
import { OauthSuccess } from './oauth-success/oauth-success';

export const routes: Routes = [
  {
    path: '',
    title: 'Home: BlogPoint',
    component: Home,
  },
  {
    path: 'posts',
    title: 'All Posts: Page',
    component: PostsView,
  },
  {
    path: 'login',
    title: 'Login: BlogPoint',
    component: LoginComponent,
  },
  {
    path: 'posts/new',
    title: 'Create Posts: Page',
    component: CreatePost,
  },
  {
    path: 'profile',
    title: 'Your Details: BlogPoint',
    component: UserProfile,
  },
  {
    path: 'register',
    title: 'Register: BlogPoint',
    component: RegisterComponent,
  },
  { path: 'oauth-success', component: OauthSuccess },
];
