import { Component } from '@angular/core';
import { PostService } from '../service/post-service';
import { Post } from '../models/Post';
import { RouterLink } from '@angular/router';
import { CommonModule, DatePipe } from '@angular/common';

@Component({
  selector: 'app-posts-view',
  imports: [RouterLink, DatePipe, CommonModule],
  templateUrl: './posts-view.html',
  styleUrl: './posts-view.css',
})
export class PostsView {
  posts: Post[] = [];
  isLoading = true;
  errorMessage: string | null = null;

  constructor(private postService: PostService) {}

  ngOnInit(): void {
    const token = localStorage.getItem('accessToken');

    this.postService.getAllPosts(token ?? undefined).subscribe({
      next: (data) => {
        this.posts = data;
        this.isLoading = false;
      },
      error: (err) => {
        console.error(err);
        this.errorMessage = 'Failed to load posts.';
        this.isLoading = false;
      },
    });
  }
}
