import { Component } from '@angular/core';
import { Post } from '../models/Post';
import { PostService } from '../service/post-service';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-create-post',
  imports: [FormsModule],
  templateUrl: './create-post.html',
  styleUrl: './create-post.css',
})
export class CreatePost {
  post: Partial<Post> = {
    title: '',
    content: '',
    createdAt: '',
  };

  constructor(private postService: PostService) {}

  submitPost() {
    this.post.createdAt = new Date().toISOString();

    // You can get the author from the JWT token on backend
    this.postService.createPost(this.post).subscribe({
      next: (res) => {
        console.log('Post created:', res);
        this.resetForm();
      },
      error: (err) => console.error('Error creating post:', err),
    });
  }

  resetForm() {
    this.post = {
      title: '',
      content: '',
      createdAt: '',
    };
  }
}
