-- ========================================================
-- Online Learning Platform - Microsoft SQL Server Schema
-- ========================================================

IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = N'learning_platform')
BEGIN
    CREATE DATABASE [learning_platform];
END
GO

USE [learning_platform];
GO

-- 1. Users Table
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='users' AND xtype='U')
BEGIN
    CREATE TABLE [dbo].[users] (
        [id] BIGINT IDENTITY(1,1) PRIMARY KEY,
        [name] NVARCHAR(150) NOT NULL,
        [email] NVARCHAR(150) NOT NULL UNIQUE,
        [password] NVARCHAR(255) NOT NULL,
        [role] NVARCHAR(50) NOT NULL,
        [bio] NVARCHAR(MAX) NULL,
        [avatar_url] NVARCHAR(500) NULL,
        [created_at] DATETIME2 DEFAULT SYSUTCDATETIME()
    );
END
GO

-- 2. Courses Table
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='courses' AND xtype='U')
BEGIN
    CREATE TABLE [dbo].[courses] (
        [id] BIGINT IDENTITY(1,1) PRIMARY KEY,
        [title] NVARCHAR(255) NOT NULL,
        [description] NVARCHAR(MAX) NULL,
        [category] NVARCHAR(100) NOT NULL,
        [level] NVARCHAR(50) NOT NULL,
        [thumbnail_url] NVARCHAR(500) NULL,
        [published] BIT DEFAULT 1,
        [instructor_id] BIGINT NOT NULL,
        [created_at] DATETIME2 DEFAULT SYSUTCDATETIME(),
        [updated_at] DATETIME2 DEFAULT SYSUTCDATETIME(),
        CONSTRAINT [fk_course_instructor] FOREIGN KEY ([instructor_id]) REFERENCES [dbo].[users] ([id]) ON DELETE CASCADE
    );
END
GO

-- 3. Lessons Table
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='lessons' AND xtype='U')
BEGIN
    CREATE TABLE [dbo].[lessons] (
        [id] BIGINT IDENTITY(1,1) PRIMARY KEY,
        [course_id] BIGINT NOT NULL,
        [title] NVARCHAR(255) NOT NULL,
        [description] NVARCHAR(MAX) NULL,
        [content_type] NVARCHAR(50) NOT NULL,
        [video_url] NVARCHAR(500) NULL,
        [content] NVARCHAR(MAX) NULL,
        [duration_minutes] INT DEFAULT 15,
        [order_index] INT NOT NULL DEFAULT 1,
        [is_free_preview] BIT DEFAULT 0,
        CONSTRAINT [fk_lesson_course] FOREIGN KEY ([course_id]) REFERENCES [dbo].[courses] ([id]) ON DELETE CASCADE
    );
END
GO

-- 4. Enrollments Table
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='enrollments' AND xtype='U')
BEGIN
    CREATE TABLE [dbo].[enrollments] (
        [id] BIGINT IDENTITY(1,1) PRIMARY KEY,
        [student_id] BIGINT NOT NULL,
        [course_id] BIGINT NOT NULL,
        [enrolled_at] DATETIME2 DEFAULT SYSUTCDATETIME(),
        [last_accessed_at] DATETIME2 DEFAULT SYSUTCDATETIME(),
        [progress_percentage] INT DEFAULT 0,
        [completed] BIT DEFAULT 0,
        [completed_at] DATETIME2 NULL,
        CONSTRAINT [uk_student_course] UNIQUE ([student_id], [course_id]),
        CONSTRAINT [fk_enrollment_student] FOREIGN KEY ([student_id]) REFERENCES [dbo].[users] ([id]),
        CONSTRAINT [fk_enrollment_course] FOREIGN KEY ([course_id]) REFERENCES [dbo].[courses] ([id])
    );
END
GO

-- 5. Lesson Progress Table
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='lesson_progress' AND xtype='U')
BEGIN
    CREATE TABLE [dbo].[lesson_progress] (
        [id] BIGINT IDENTITY(1,1) PRIMARY KEY,
        [student_id] BIGINT NOT NULL,
        [lesson_id] BIGINT NOT NULL,
        [course_id] BIGINT NOT NULL,
        [completed] BIT DEFAULT 1,
        [completed_at] DATETIME2 DEFAULT SYSUTCDATETIME(),
        CONSTRAINT [uk_student_lesson] UNIQUE ([student_id], [lesson_id]),
        CONSTRAINT [fk_progress_student] FOREIGN KEY ([student_id]) REFERENCES [dbo].[users] ([id]),
        CONSTRAINT [fk_progress_lesson] FOREIGN KEY ([lesson_id]) REFERENCES [dbo].[lessons] ([id]),
        CONSTRAINT [fk_progress_course] FOREIGN KEY ([course_id]) REFERENCES [dbo].[courses] ([id])
    );
END
GO

-- 6. Quizzes Table
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='quizzes' AND xtype='U')
BEGIN
    CREATE TABLE [dbo].[quizzes] (
        [id] BIGINT IDENTITY(1,1) PRIMARY KEY,
        [course_id] BIGINT NOT NULL,
        [title] NVARCHAR(255) NOT NULL,
        [description] NVARCHAR(MAX) NULL,
        [passing_score] INT DEFAULT 70,
        [created_at] DATETIME2 DEFAULT SYSUTCDATETIME(),
        CONSTRAINT [fk_quiz_course] FOREIGN KEY ([course_id]) REFERENCES [dbo].[courses] ([id]) ON DELETE CASCADE
    );
END
GO

-- 7. Quiz Questions Table
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='quiz_questions' AND xtype='U')
BEGIN
    CREATE TABLE [dbo].[quiz_questions] (
        [id] BIGINT IDENTITY(1,1) PRIMARY KEY,
        [quiz_id] BIGINT NOT NULL,
        [question_text] NVARCHAR(MAX) NOT NULL,
        [order_index] INT DEFAULT 1,
        [explanation] NVARCHAR(MAX) NULL,
        CONSTRAINT [fk_question_quiz] FOREIGN KEY ([quiz_id]) REFERENCES [dbo].[quizzes] ([id]) ON DELETE CASCADE
    );
END
GO

-- 8. Quiz Options Table
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='quiz_options' AND xtype='U')
BEGIN
    CREATE TABLE [dbo].[quiz_options] (
        [id] BIGINT IDENTITY(1,1) PRIMARY KEY,
        [question_id] BIGINT NOT NULL,
        [option_text] NVARCHAR(500) NOT NULL,
        [is_correct] BIT DEFAULT 0,
        CONSTRAINT [fk_option_question] FOREIGN KEY ([question_id]) REFERENCES [dbo].[quiz_questions] ([id]) ON DELETE CASCADE
    );
END
GO

-- 9. Quiz Submissions Table
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='quiz_submissions' AND xtype='U')
BEGIN
    CREATE TABLE [dbo].[quiz_submissions] (
        [id] BIGINT IDENTITY(1,1) PRIMARY KEY,
        [student_id] BIGINT NOT NULL,
        [quiz_id] BIGINT NOT NULL,
        [score] INT NOT NULL,
        [correct_answers] INT NOT NULL,
        [total_questions] INT NOT NULL,
        [passed] BIT NOT NULL,
        [submitted_at] DATETIME2 DEFAULT SYSUTCDATETIME(),
        CONSTRAINT [fk_sub_student] FOREIGN KEY ([student_id]) REFERENCES [dbo].[users] ([id]),
        CONSTRAINT [fk_sub_quiz] FOREIGN KEY ([quiz_id]) REFERENCES [dbo].[quizzes] ([id])
    );
END
GO

-- 10. Badges Table
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='badges' AND xtype='U')
BEGIN
    CREATE TABLE [dbo].[badges] (
        [id] BIGINT IDENTITY(1,1) PRIMARY KEY,
        [code] NVARCHAR(50) NOT NULL UNIQUE,
        [title] NVARCHAR(100) NOT NULL,
        [description] NVARCHAR(MAX) NULL,
        [icon_name] NVARCHAR(50) NULL
    );
END
GO

-- 11. User Badges Table
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='user_badges' AND xtype='U')
BEGIN
    CREATE TABLE [dbo].[user_badges] (
        [id] BIGINT IDENTITY(1,1) PRIMARY KEY,
        [user_id] BIGINT NOT NULL,
        [badge_id] BIGINT NOT NULL,
        [awarded_at] DATETIME2 DEFAULT SYSUTCDATETIME(),
        CONSTRAINT [uk_user_badge] UNIQUE ([user_id], [badge_id]),
        CONSTRAINT [fk_user_badge_user] FOREIGN KEY ([user_id]) REFERENCES [dbo].[users] ([id]),
        CONSTRAINT [fk_user_badge_badge] FOREIGN KEY ([badge_id]) REFERENCES [dbo].[badges] ([id])
    );
END
GO
